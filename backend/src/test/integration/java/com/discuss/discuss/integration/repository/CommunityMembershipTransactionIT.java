package com.discuss.discuss.integration.repository;

import com.discuss.discuss.DiscussApplication;
import com.discuss.discuss.entity.Community;
import com.discuss.discuss.entity.CommunityMember;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.repository.CommunityMemberRepository;
import com.discuss.discuss.repository.CommunityRepository;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.service.community.CommunityMemberService;
import com.discuss.discuss.support.containers.FullStackEnvironment;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(classes = DiscussApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.config.location=classpath:application-test.yml")
class CommunityMembershipTransactionIT extends FullStackEnvironment {
    @Autowired CommunityMemberService service;
    @Autowired CommunityMemberRepository members;
    @Autowired CommunityRepository communities;
    @Autowired UserRepository users;
    @Autowired PlatformTransactionManager manager;

    private User owner;
    private User successor;
    private Community community;
    private Long ownerMembershipId;
    private Long successorMembershipId;

    @BeforeEach
    void createCommittedFixture() {
        new TransactionTemplate(manager).executeWithoutResult(status -> {
            owner = saveUser();
            successor = saveUser();
            community = communities.save(Community.builder().name("tx_" + UUID.randomUUID())
                    .owner(owner).visibility(CommunityVisibility.PRIVATE).status(CommunityStatus.ACTIVE).build());
            ownerMembershipId = saveMember(owner, CommunityRole.OWNER).getId();
            successorMembershipId = saveMember(successor, CommunityRole.MEMBER).getId();
        });
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(owner.getUsername(), "test", List.of()));
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void cleanFixture() {
        SecurityContextHolder.clearContext();
        if (community == null) return;
        new TransactionTemplate(manager).executeWithoutResult(status -> {
            members.deleteAllById(List.of(ownerMembershipId, successorMembershipId));
            members.flush();
            communities.deleteById(community.getId());
            communities.flush();
            users.deleteAllById(List.of(owner.getId(), successor.getId()));
        });
    }

    @Test
    void transferOwnershipCommitsCommunityAndBothMembershipRolesTogether() {
        service.transferOwnership(community.getName(), successor.getUsername());
        assertPersistedOwnership(successor.getId(), CommunityRole.MODERATOR, CommunityRole.OWNER);
    }

    @Test
    void transferOwnershipRollsBackAllThreeRowsWhenEnclosingWorkflowFails() {
        assertThatThrownBy(() -> new TransactionTemplate(manager).executeWithoutResult(status -> {
            service.transferOwnership(community.getName(), successor.getUsername());
            // Force SQL before the failure so this checks rollback of written rows, not just in-memory state.
            members.flush();
            communities.flush();
            throw new IllegalStateException("abort ownership workflow");
        })).isInstanceOf(IllegalStateException.class).hasMessage("abort ownership workflow");

        assertPersistedOwnership(owner.getId(), CommunityRole.OWNER, CommunityRole.MEMBER);
    }

    private void assertPersistedOwnership(Long ownerId, CommunityRole oldOwnerRole, CommunityRole successorRole) {
        // A fresh transaction prevents assertions from observing the entity state of the failed workflow.
        new TransactionTemplate(manager).executeWithoutResult(status -> {
            assertThat(communities.findById(community.getId()).orElseThrow().getOwner().getId()).isEqualTo(ownerId);
            var previous = members.findById(ownerMembershipId).orElseThrow();
            var next = members.findById(successorMembershipId).orElseThrow();
            assertThat(previous.getRole()).isEqualTo(oldOwnerRole);
            assertThat(next.getRole()).isEqualTo(successorRole);
            assertThat(previous.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
            assertThat(next.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
        });
    }

    private User saveUser() {
        String username = "tx_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        return users.save(User.builder().username(username).email(username + "@example.test")
                .role(UserRole.USER).status(UserStatus.ACTIVE).build());
    }

    private CommunityMember saveMember(User user, CommunityRole role) {
        return members.save(CommunityMember.builder().community(community).user(user)
                .role(role).status(MembershipStatus.ACTIVE).build());
    }
}
