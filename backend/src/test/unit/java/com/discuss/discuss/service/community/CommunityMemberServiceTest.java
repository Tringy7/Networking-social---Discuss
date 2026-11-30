package com.discuss.discuss.service.community;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.community.CommunityErrorCode;
import com.discuss.discuss.exception.community.CommunityException;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.*;
import com.discuss.discuss.service.community.*;
import com.discuss.discuss.service.notification.NotificationEvents;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommunityMemberServiceTest {
    private final CommunityMemberRepository members = mock(CommunityMemberRepository.class);
    private final CommunitySupport support = mock(CommunitySupport.class);
    private final UserService users = mock(UserService.class);
    private final CommunityRepository communities = mock(CommunityRepository.class);
    private final CommunityJoinRequestRepository requests = mock(CommunityJoinRequestRepository.class);
    private final CommunityAuthorizationService authorization = mock(CommunityAuthorizationService.class);
    private final NotificationEvents events = mock(NotificationEvents.class);
    private final CommunityMemberService service = new CommunityMemberService(members, support, users,
            communities, requests, authorization, new PageMapper(), events);
    private final User actor = User.builder().id(1L).username("owner").status(UserStatus.ACTIVE).build();
    private final User target = User.builder().id(2L).username("applicant").status(UserStatus.ACTIVE).build();
    private final Community community = Community.builder().id(3L).name("java").owner(actor)
            .status(CommunityStatus.ACTIVE).visibility(CommunityVisibility.PUBLIC).build();

    @Test
    void addOwnerCreatesAnActiveOwnerWithTheGivenCommunityAndUser() {
        when(members.save(any())).thenAnswer(call -> call.getArgument(0));
        var result = service.addOwner(community, actor);
        assertThat(result.getCommunity()).isSameAs(community);
        assertThat(result.getUser()).isSameAs(actor);
        assertThat(result.getRole()).isEqualTo(CommunityRole.OWNER);
        assertThat(result.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
        assertThat(result.getJoinedAt()).isNotNull();
    }

    @Test
    void appointModeratorPromotesAnActiveMember() {
        managementContext();
        var member = membership(target, CommunityRole.MEMBER, MembershipStatus.ACTIVE);
        service.appointModerator("java", "applicant");
        assertThat(member.getRole()).isEqualTo(CommunityRole.MODERATOR);
        verify(members).save(member);
    }

    @ParameterizedTest
    @EnumSource(value = CommunityRole.class, names = {"OWNER", "MODERATOR"})
    void appointModeratorRejectsAnOwnerOrExistingModerator(CommunityRole role) {
        managementContext();
        var member = membership(target, role, MembershipStatus.ACTIVE);
        assertError(() -> service.appointModerator("java", "applicant"), CommunityErrorCode.FORBIDDEN);
        assertThat(member.getRole()).isEqualTo(role);
        verify(members, never()).save(any());
    }

    @Test
    void appointModeratorRejectsNonOwnerBeforeResolvingTarget() {
        currentContext();
        membership(actor, CommunityRole.MODERATOR, MembershipStatus.ACTIVE);
        assertError(() -> service.appointModerator("java", "applicant"), CommunityErrorCode.FORBIDDEN);
        verify(users, never()).getActiveByUsername(anyString());
    }

    @Test
    void removeModeratorDemotesToMemberWithoutChangingActiveStatus() {
        managementContext();
        var member = membership(target, CommunityRole.MODERATOR, MembershipStatus.ACTIVE);
        service.removeModerator("java", "applicant");
        assertThat(member.getRole()).isEqualTo(CommunityRole.MEMBER);
        assertThat(member.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
        verify(members).save(member);
    }

    @Test
    void removeModeratorRejectsOrdinaryMember() {
        managementContext();
        membership(target, CommunityRole.MEMBER, MembershipStatus.ACTIVE);
        assertError(() -> service.removeModerator("java", "applicant"), CommunityErrorCode.MODERATOR_NOT_FOUND);
        verify(members, never()).save(any());
    }

    @Test
    void countActiveMembersReturnsOnlyTheActiveCount() {
        when(members.countByCommunityAndStatus(community, MembershipStatus.ACTIVE)).thenReturn(7L);
        assertThat(service.countActiveMembers(community)).isEqualTo(7);
    }

    @Test
    void getJoinedCommunitiesUsesTheCurrentUserAndActiveStatus() {
        when(users.getCurrentUser()).thenReturn(actor);
        var pageable = PageRequest.of(1, 5);
        var page = new PageImpl<>(List.<CommunityMember>of(), pageable, 0);
        when(members.findByUserAndStatus(actor, MembershipStatus.ACTIVE, pageable)).thenReturn(page);
        assertThat(service.getJoinedCommunities(pageable)).isSameAs(page);
    }

    @Test
    void getCommunityMembersPreservesRoleFilterAndPagination() {
        var pageable = PageRequest.of(0, 5);
        var page = new PageImpl<>(List.<CommunityMember>of());
        when(members.findCommunityMembers(community, MembershipStatus.ACTIVE, CommunityRole.MODERATOR, pageable))
                .thenReturn(page);
        assertThat(service.getCommunityMembers(community, CommunityRole.MODERATOR, pageable)).isSameAs(page);
    }

    @Test
    void joinCommunityCreatesMemberWhenAnActiveOwnerExists() {
        currentContext();
        when(members.existsByCommunityAndRoleAndStatus(community, CommunityRole.OWNER, MembershipStatus.ACTIVE))
                .thenReturn(true);
        when(members.save(any())).thenAnswer(call -> call.getArgument(0));
        var result = service.joinCommunity("java");
        assertThat(result).isEqualTo(new CommunityMemberService.JoinResult(CommunityRole.MEMBER, false));
        verify(members).save(argThat(m -> m.getUser() == actor && m.getCommunity() == community
                && m.getStatus() == MembershipStatus.ACTIVE && m.getRole() == CommunityRole.MEMBER));
        verify(events).enqueueCommunityMembershipNotification(NotificationEventType.COMMUNITY_JOINED, 1L, 3L);
    }

    @Test
    void joinCommunityAssignsOwnerWhenNoActiveOwnerExists() {
        currentContext();
        community.setOwner(null);
        when(members.save(any())).thenAnswer(call -> call.getArgument(0));
        assertThat(service.joinCommunity("java").role()).isEqualTo(CommunityRole.OWNER);
        assertThat(community.getOwner()).isSameAs(actor);
        verify(communities).save(community);
    }

    @ParameterizedTest
    @EnumSource(value = MembershipStatus.class, names = {"LEFT", "KICKED"})
    void joinCommunityReactivatesExistingMembershipAndClearsDeparture(MembershipStatus status) {
        currentContext();
        var member = membership(actor, CommunityRole.MODERATOR, status);
        member.setLeftAt(LocalDateTime.of(2020, 1, 1, 0, 0));
        when(members.existsByCommunityAndRoleAndStatus(community, CommunityRole.OWNER, MembershipStatus.ACTIVE))
                .thenReturn(true);
        service.joinCommunity("java");
        assertThat(member.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
        assertThat(member.getRole()).isEqualTo(CommunityRole.MEMBER);
        assertThat(member.getLeftAt()).isNull();
        assertThat(member.getJoinedAt()).isNotNull();
        verify(members).save(member);
    }

    @Test
    void joinCommunityRejectsActiveMemberWithoutCreatingAnotherMembership() {
        currentContext();
        membership(actor, CommunityRole.MEMBER, MembershipStatus.ACTIVE);
        assertError(() -> service.joinCommunity("java"), CommunityErrorCode.ALREADY_MEMBER);
        verifyNoInteractions(requests, events);
        verify(members, never()).save(any());
    }

    @Test
    void joinCommunityRejectsBannedMemberBeforeCreatingARequest() {
        currentContext();
        community.setVisibility(CommunityVisibility.PRIVATE);
        membership(actor, CommunityRole.MEMBER, MembershipStatus.BANNED);
        assertError(() -> service.joinCommunity("java"), CommunityErrorCode.MEMBER_BANNED);
        verifyNoInteractions(requests, events);
    }

    @Test
    void joinCommunityCreatesPrivateRequestWithoutActivatingMembership() {
        currentContext();
        community.setVisibility(CommunityVisibility.PRIVATE);
        assertThat(service.joinCommunity("java")).isEqualTo(new CommunityMemberService.JoinResult(null, true));
        verify(requests).save(argThat(r -> r.getCommunity() == community && r.getApplicant() == actor
                && r.getStatus() == CommunityJoinRequest.Status.PENDING));
        verify(members, never()).save(any());
        verify(events).enqueueCommunityMembershipNotification(NotificationEventType.COMMUNITY_JOIN_REQUESTED, 1L, 3L);
    }

    @Test
    void joinCommunityReusesPendingPrivateRequestWithoutDuplicateNotification() {
        currentContext();
        community.setVisibility(CommunityVisibility.PRIVATE);
        when(requests.findByCommunityAndApplicantAndStatus(community, actor, CommunityJoinRequest.Status.PENDING))
                .thenReturn(Optional.of(new CommunityJoinRequest(community, actor)));
        assertThat(service.joinCommunity("java").pending()).isTrue();
        verify(requests, never()).save(any());
        verifyNoInteractions(events);
    }

    @Test
    void joinCommunityClosesAnOldRequestWhenCommunityIsNowPublic() {
        currentContext();
        var request = new CommunityJoinRequest(community, actor);
        when(requests.findByCommunityAndApplicantAndStatus(community, actor, CommunityJoinRequest.Status.PENDING))
                .thenReturn(Optional.of(request));
        when(members.save(any())).thenAnswer(call -> call.getArgument(0));
        service.joinCommunity("java");
        assertThat(request.getStatus()).isEqualTo(CommunityJoinRequest.Status.CLOSED);
    }

    @Test
    void listJoinRequestsMapsPendingRequestsForAuthorizedStaff() {
        var request = new CommunityJoinRequest(community, target);
        community.setVisibility(CommunityVisibility.PRIVATE);
        when(users.getCurrentUser()).thenReturn(actor);
        when(support.getCommunityByNameAndStatusActive("java")).thenReturn(community);
        var pageable = PageRequest.of(0, 5);
        when(requests.findByCommunityAndStatus(community, CommunityJoinRequest.Status.PENDING, pageable))
                .thenReturn(new PageImpl<>(List.of(request)));
        var result = service.listJoinRequests("java", false, pageable);
        assertThat(result.getContent()).singleElement().satisfies(dto -> {
            assertThat(dto.applicantId()).isEqualTo(target.getId());
            assertThat(dto.status()).isEqualTo(CommunityJoinRequest.Status.PENDING);
        });
        verify(authorization).requireModeratorOrOwner(community, actor);
        verify(requests, never()).findByCommunityAndStatusNot(any(), any(), any());
    }

    @Test
    void listJoinRequestsRejectsPublicCommunity() {
        when(users.getCurrentUser()).thenReturn(actor);
        when(support.getCommunityByNameAndStatusActive("java")).thenReturn(community);
        assertError(() -> service.listJoinRequests("java", false, PageRequest.of(0, 5)),
                CommunityErrorCode.JOIN_REQUESTS_PRIVATE_ONLY);
        verifyNoInteractions(requests);
    }

    @Test
    void reviewJoinRequestApprovesAndActivatesApplicant() {
        var request = reviewContext();
        when(members.save(any())).thenAnswer(call -> call.getArgument(0));
        var result = service.reviewJoinRequest("java", 8L, true);
        assertThat(result.status()).isEqualTo(CommunityJoinRequest.Status.APPROVED);
        assertThat(result.reviewerId()).isEqualTo(actor.getId());
        assertThat(result.reviewedAt()).isNotNull();
        assertThat(request.getReviewer()).isSameAs(actor);
        verify(members).save(argThat(m -> m.getUser() == target && m.getStatus() == MembershipStatus.ACTIVE));
        verify(events).enqueueCommunityMembershipNotification(NotificationEventType.COMMUNITY_JOIN_APPROVED, 2L, 3L);
    }

    @Test
    void reviewJoinRequestRejectsWithoutCreatingMembership() {
        reviewContext();
        var result = service.reviewJoinRequest("java", 8L, false);
        assertThat(result.status()).isEqualTo(CommunityJoinRequest.Status.REJECTED);
        verify(members, never()).save(any());
        verify(events).enqueueCommunityMembershipNotification(NotificationEventType.COMMUNITY_JOIN_REJECTED, 2L, 3L);
    }

    @Test
    void reviewJoinRequestRejectsMissingRequest() {
        currentContext();
        community.setVisibility(CommunityVisibility.PRIVATE);
        assertError(() -> service.reviewJoinRequest("java", 8L, true), CommunityErrorCode.JOIN_REQUEST_NOT_FOUND);
        verifyNoInteractions(events);
    }

    @Test
    void reviewJoinRequestCannotReviewAnAlreadyClosedRequest() {
        var request = reviewContext();
        request.close();
        assertError(() -> service.reviewJoinRequest("java", 8L, true), CommunityErrorCode.JOIN_REQUEST_ALREADY_REVIEWED);
        assertThat(request.getStatus()).isEqualTo(CommunityJoinRequest.Status.CLOSED);
        verify(members, never()).save(any());
        verifyNoInteractions(events);
    }

    @ParameterizedTest
    @EnumSource(value = UserStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "ACTIVE")
    void reviewJoinRequestDoesNotApproveInactiveApplicant(UserStatus status) {
        var request = reviewContext();
        target.setStatus(status);
        assertError(() -> service.reviewJoinRequest("java", 8L, true), CommunityErrorCode.FORBIDDEN);
        assertThat(request.getStatus()).isEqualTo(CommunityJoinRequest.Status.PENDING);
        verify(members, never()).save(any());
        verifyNoInteractions(events);
    }

    @Test
    void getActiveRoleReturnsNullWithoutActiveMembership() {
        assertThat(service.getActiveRole(community, actor)).isNull();
    }

    @Test
    void getActiveRoleReturnsThePersistedRole() {
        when(members.findByCommunityAndUserAndStatus(community, actor, MembershipStatus.ACTIVE))
                .thenReturn(Optional.of(CommunityMember.builder().role(CommunityRole.MODERATOR).build()));
        assertThat(service.getActiveRole(community, actor)).isEqualTo(CommunityRole.MODERATOR);
    }

    @Test
    void hasPendingJoinRequestIsFalseWhenNoPendingRequestExists() {
        assertThat(service.hasPendingJoinRequest(community, actor)).isFalse();
    }

    @Test
    void hasPendingJoinRequestIsTrueForPendingApplicant() {
        when(requests.findByCommunityAndApplicantAndStatus(community, actor, CommunityJoinRequest.Status.PENDING))
                .thenReturn(Optional.of(new CommunityJoinRequest(community, actor)));
        assertThat(service.hasPendingJoinRequest(community, actor)).isTrue();
    }

    @Test
    void leaveCommunityMarksAnOrdinaryMemberLeft() {
        currentContext();
        var member = membership(actor, CommunityRole.MEMBER, MembershipStatus.ACTIVE);
        service.leaveCommunity("java");
        assertThat(member.getStatus()).isEqualTo(MembershipStatus.LEFT);
        assertThat(member.getLeftAt()).isNotNull();
        verify(members).save(member);
        verifyNoInteractions(communities);
    }

    @Test
    void leaveCommunityTransfersOwnershipToModeratorBeforeOrdinaryMember() {
        managementContext();
        var successor = CommunityMember.builder().community(community).user(target)
                .role(CommunityRole.MODERATOR).status(MembershipStatus.ACTIVE).build();
        when(members.findFirstByCommunityAndRoleAndStatusOrderByJoinedAtAsc(
                community, CommunityRole.MODERATOR, MembershipStatus.ACTIVE)).thenReturn(Optional.of(successor));
        service.leaveCommunity("java");
        assertThat(community.getOwner()).isSameAs(target);
        assertThat(successor.getRole()).isEqualTo(CommunityRole.OWNER);
        verify(members, never()).findFirstByCommunityAndRoleAndStatusOrderByJoinedAtAsc(
                community, CommunityRole.MEMBER, MembershipStatus.ACTIVE);
    }

    @Test
    void leaveCommunityPreventsLastPrivateOwnerFromLeaving() {
        managementContext();
        community.setVisibility(CommunityVisibility.PRIVATE);
        assertError(() -> service.leaveCommunity("java"), CommunityErrorCode.OWNER_CANNOT_LEAVE);
        assertThat(community.getOwner()).isSameAs(actor);
        verify(members, never()).save(any());
        verify(communities, never()).save(any());
    }

    @Test
    void leaveCommunityRejectsMissingMembership() {
        currentContext();
        assertError(() -> service.leaveCommunity("java"), CommunityErrorCode.NOT_A_MEMBER);
        verify(members, never()).save(any());
    }

    @Test
    void kickMemberMarksActiveTargetKicked() {
        currentContext();
        when(users.getActiveByUsername("applicant")).thenReturn(target);
        var member = membership(target, CommunityRole.MEMBER, MembershipStatus.ACTIVE);
        service.kickMember("java", "applicant");
        assertThat(member.getStatus()).isEqualTo(MembershipStatus.KICKED);
        assertThat(member.getLeftAt()).isNotNull();
        verify(authorization).requireModeratorOrOwner(community, actor);
        verify(members).save(member);
    }

    @Test
    void kickMemberCannotRemoveOwner() {
        currentContext();
        when(users.getActiveByUsername("applicant")).thenReturn(target);
        membership(target, CommunityRole.OWNER, MembershipStatus.ACTIVE);
        assertError(() -> service.kickMember("java", "applicant"), CommunityErrorCode.OWNER_CANNOT_LEAVE);
        verify(members, never()).save(any());
    }

    @Test
    void transferOwnershipChangesOwnerAndKeepsPreviousOwnerAsModerator() {
        managementContext();
        var targetMembership = membership(target, CommunityRole.MEMBER, MembershipStatus.ACTIVE);
        service.transferOwnership("java", "applicant");
        assertThat(community.getOwner()).isSameAs(target);
        assertThat(targetMembership.getRole()).isEqualTo(CommunityRole.OWNER);
        verify(members).save(argThat(m -> m.getUser() == actor && m.getRole() == CommunityRole.MODERATOR
                && m.getStatus() == MembershipStatus.ACTIVE));
        verify(communities).save(community);
    }

    @Test
    void transferOwnershipRejectsSelfTransferWithoutSaving() {
        managementContext();
        when(users.getActiveByUsername("owner")).thenReturn(actor);
        assertError(() -> service.transferOwnership("java", "owner"), CommunityErrorCode.FORBIDDEN);
        verify(members, never()).save(any());
        verify(communities, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = MembershipStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "ACTIVE")
    void transferOwnershipRejectsInactiveTargetWithoutChangingOwner(MembershipStatus status) {
        managementContext();
        membership(target, CommunityRole.MEMBER, status);
        assertError(() -> service.transferOwnership("java", "applicant"), CommunityErrorCode.NOT_A_MEMBER);
        assertThat(community.getOwner()).isSameAs(actor);
        verify(members, never()).save(any());
        verify(communities, never()).save(any());
    }

    private void currentContext() {
        when(users.getCurrentUser()).thenReturn(actor);
        when(support.getActiveCommunityForMembership("java")).thenReturn(community);
    }

    private void managementContext() {
        currentContext();
        membership(actor, CommunityRole.OWNER, MembershipStatus.ACTIVE);
        when(users.getActiveByUsername("applicant")).thenReturn(target);
    }

    private CommunityMember membership(User user, CommunityRole role, MembershipStatus status) {
        var member = CommunityMember.builder().community(community).user(user).role(role).status(status).build();
        when(members.findByCommunityAndUser(community, user)).thenReturn(Optional.of(member));
        return member;
    }

    private CommunityJoinRequest reviewContext() {
        currentContext();
        community.setVisibility(CommunityVisibility.PRIVATE);
        var request = new CommunityJoinRequest(community, target);
        when(requests.findByIdAndCommunity(8L, community)).thenReturn(Optional.of(request));
        return request;
    }

    private void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable action, CommunityErrorCode error) {
        assertThatExceptionOfType(CommunityException.class).isThrownBy(action)
                .extracting(CommunityException::getError).isEqualTo(error);
    }
}
