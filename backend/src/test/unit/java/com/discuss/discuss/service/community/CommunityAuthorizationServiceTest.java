package com.discuss.discuss.service.community;

import com.discuss.discuss.service.community.*;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.community.*;
import com.discuss.discuss.repository.CommunityMemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommunityAuthorizationServiceTest {
    private final CommunityMemberRepository members = mock(CommunityMemberRepository.class);
    private final CommunityAuthorizationService authorization = new CommunityAuthorizationService(members);
    private final User user = User.builder().id(1L).build();
    private final Community community = Community.builder().status(CommunityStatus.ACTIVE)
            .visibility(CommunityVisibility.PUBLIC).build();

    @Test
    void allowsPublicCommentFromNonmemberButDeniesPrivateComment() {
        authorization.requireCommentPermission(community, user);

        community.setVisibility(CommunityVisibility.PRIVATE);
        assertThatExceptionOfType(CommunityException.class)
                .isThrownBy(() -> authorization.requireCommentPermission(community, user))
                .extracting(CommunityException::getError).isEqualTo(CommunityErrorCode.ACTIVE_MEMBERSHIP_REQUIRED);
    }

    @Test
    void rejectsBannedMemberEvenInPublicCommunity() {
        when(members.findByCommunityAndUser(community, user)).thenReturn(
                Optional.of(CommunityMember.builder().status(MembershipStatus.BANNED).build()));

        assertThatExceptionOfType(CommunityException.class)
                .isThrownBy(() -> authorization.requireCommentPermission(community, user))
                .extracting(CommunityException::getError).isEqualTo(CommunityErrorCode.MEMBER_BANNED);
    }

    @ParameterizedTest
    @EnumSource(value = CommunityRole.class, names = {"MODERATOR", "OWNER"})
    void permitsActiveStaffToModerate(CommunityRole role) {
        when(members.findByCommunityAndUserAndStatus(community, user, MembershipStatus.ACTIVE))
                .thenReturn(Optional.of(CommunityMember.builder().role(role).build()));

        authorization.requireModeratorOrOwner(community, user);
    }

    @Test
    void requireMembershipReturnsTheActiveMembership() {
        var member = CommunityMember.builder().status(MembershipStatus.ACTIVE).build();
        when(members.findByCommunityAndUserAndStatus(community, user, MembershipStatus.ACTIVE))
                .thenReturn(Optional.of(member));

        assertThat(authorization.requireMembership(community, user)).isSameAs(member);
    }

    @Test
    void requireMembershipRejectsMissingActiveMembership() {
        assertError(() -> authorization.requireMembership(community, user),
                CommunityErrorCode.ACTIVE_MEMBERSHIP_REQUIRED);
    }

    @Test
    void requireCommentPermissionRejectsAnonymousUserBeforeLookingUpMembership() {
        assertError(() -> authorization.requireCommentPermission(community, null),
                CommunityErrorCode.COMMENT_PERMISSION_DENIED);
        verifyNoInteractions(members);
    }

    @ParameterizedTest
    @EnumSource(value = CommunityStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "ACTIVE")
    void requireCommentPermissionRejectsInactiveCommunity(CommunityStatus status) {
        community.setStatus(status);
        assertError(() -> authorization.requireCommentPermission(community, user),
                CommunityErrorCode.COMMENT_PERMISSION_DENIED);
        verifyNoInteractions(members);
    }

    @Test
    void requireCommentPermissionAllowsActivePrivateMember() {
        community.setVisibility(CommunityVisibility.PRIVATE);
        when(members.findByCommunityAndUser(community, user)).thenReturn(Optional.of(
                CommunityMember.builder().status(MembershipStatus.ACTIVE).build()));

        assertThatCode(() -> authorization.requireCommentPermission(community, user)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @EnumSource(value = MembershipStatus.class, names = {"LEFT", "KICKED"})
    void requireCommentPermissionRejectsInactivePrivateMember(MembershipStatus status) {
        community.setVisibility(CommunityVisibility.PRIVATE);
        when(members.findByCommunityAndUser(community, user)).thenReturn(Optional.of(
                CommunityMember.builder().status(status).build()));

        assertError(() -> authorization.requireCommentPermission(community, user),
                CommunityErrorCode.ACTIVE_MEMBERSHIP_REQUIRED);
    }

    @Test
    void requireModeratorOrOwnerRejectsOrdinaryMember() {
        when(members.findByCommunityAndUserAndStatus(community, user, MembershipStatus.ACTIVE))
                .thenReturn(Optional.of(CommunityMember.builder().role(CommunityRole.MEMBER).build()));

        assertError(() -> authorization.requireModeratorOrOwner(community, user),
                CommunityErrorCode.MODERATOR_OR_OWNER_REQUIRED);
    }

    @Test
    void requireOwnerAllowsOwner() {
        when(members.findByCommunityAndUserAndStatus(community, user, MembershipStatus.ACTIVE))
                .thenReturn(Optional.of(CommunityMember.builder().role(CommunityRole.OWNER).build()));

        assertThatCode(() -> authorization.requireOwner(community, user)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @EnumSource(value = CommunityRole.class, names = {"MEMBER", "MODERATOR"})
    void requireOwnerRejectsOtherRoles(CommunityRole role) {
        when(members.findByCommunityAndUserAndStatus(community, user, MembershipStatus.ACTIVE))
                .thenReturn(Optional.of(CommunityMember.builder().role(role).build()));

        assertError(() -> authorization.requireOwner(community, user), CommunityErrorCode.OWNER_REQUIRED);
    }

    private void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable action, CommunityErrorCode error) {
        assertThatExceptionOfType(CommunityException.class).isThrownBy(action)
                .extracting(CommunityException::getError).isEqualTo(error);
    }
}
