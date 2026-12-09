package com.discuss.discuss.service.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.UserFollow;
import com.discuss.discuss.entity.UserProfile;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.exception.follow.FollowErrorCode;
import com.discuss.discuss.exception.follow.FollowException;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.UserFollowRepository;
import com.discuss.discuss.service.media.MinioService;
import com.discuss.discuss.service.notification.NotificationEvents;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class UserFollowServiceTest {

    private final UserService userService = org.mockito.Mockito.mock(UserService.class);
    private final UserFollowRepository followRepository = org.mockito.Mockito.mock(UserFollowRepository.class);
    private final PageMapper pageMapper = new PageMapper();
    private final MinioService minioService = org.mockito.Mockito.mock(MinioService.class);
    private final NotificationEvents notificationEvents = org.mockito.Mockito.mock(NotificationEvents.class);
    private final UserFollowService followService = new UserFollowService(
            userService, followRepository, pageMapper, minioService, notificationEvents);

    private final User follower = User.builder().id(1L).username("follower").status(UserStatus.ACTIVE).build();
    private final User followed = User.builder().id(2L).username("followed").status(UserStatus.ACTIVE).build();

    @Test
    void followCreatesRelationAndQueuesNotificationWhenNotFollowingYet() {
        when(userService.getCurrentUser()).thenReturn(follower);
        when(userService.getActiveById(2L)).thenReturn(followed);
        when(followRepository.existsByFollower_IdAndFollowed_Id(1L, 2L)).thenReturn(false, true);
        stubCounts();

        var result = followService.follow(2L);

        assertThat(result.isFollowing()).isTrue();
        assertThat(result.getFollowersCount()).isEqualTo(4);
        assertThat(result.getFollowingCount()).isEqualTo(3);
        verify(followRepository).saveAndFlush(any(UserFollow.class));
        verify(notificationEvents).enqueueUserFollowedNotification(1L, 2L);
    }

    @Test
    void followDoesNotCreateRelationOrNotifyWhenAlreadyFollowing() {
        when(userService.getCurrentUser()).thenReturn(follower);
        when(userService.getActiveById(2L)).thenReturn(followed);
        when(followRepository.existsByFollower_IdAndFollowed_Id(1L, 2L)).thenReturn(true);
        stubCounts();

        followService.follow(2L);

        verify(followRepository, never()).saveAndFlush(any(UserFollow.class));
        verify(notificationEvents, never()).enqueueUserFollowedNotification(any(), any());
    }

    @Test
    void followRejectsFollowingYourself() {
        when(userService.getCurrentUser()).thenReturn(follower);
        when(userService.getActiveById(1L)).thenReturn(follower);

        assertThatThrownBy(() -> followService.follow(1L))
                .isInstanceOf(FollowException.class)
                .extracting(exception -> ((FollowException) exception).getError())
                .isEqualTo(FollowErrorCode.INVALID_FOLLOW_TARGET);

        verify(followRepository, never()).saveAndFlush(any(UserFollow.class));
    }

    @Test
    void unfollowDeletesExistingRelation() {
        UserFollow relation = UserFollow.builder().follower(follower).followed(followed).build();
        when(userService.getCurrentUser()).thenReturn(follower);
        when(userService.getActiveById(2L)).thenReturn(followed);
        when(followRepository.findByFollower_IdAndFollowed_Id(1L, 2L)).thenReturn(Optional.of(relation));
        stubCounts();

        followService.unfollow(2L);

        verify(followRepository).delete(relation);
    }

    @Test
    void unfollowDoesNothingWhenRelationDoesNotExist() {
        when(userService.getCurrentUser()).thenReturn(follower);
        when(userService.getActiveById(2L)).thenReturn(followed);
        when(followRepository.findByFollower_IdAndFollowed_Id(1L, 2L)).thenReturn(Optional.empty());
        stubCounts();

        followService.unfollow(2L);

        verify(followRepository, never()).delete(any(UserFollow.class));
    }

    @Test
    void getFollowersReturnsFollowerDetails() {
        UserProfile profile = UserProfile.builder().displayName("Follower name").avatar("avatar-key").build();
        follower.setProfile(profile);
        Pageable requestedPage = PageRequest.of(0, 20);
        Pageable sortedPage = PageRequest.of(0, 20,
                org.springframework.data.domain.Sort.by(
                        org.springframework.data.domain.Sort.Order.desc("createdAt"),
                        org.springframework.data.domain.Sort.Order.desc("id")));
        when(userService.getActiveById(2L)).thenReturn(followed);
        when(followRepository.findByFollowed_IdAndFollower_Status(2L, UserStatus.ACTIVE, sortedPage))
                .thenReturn(new PageImpl<>(List.of(UserFollow.builder().follower(follower).followed(followed).build()),
                        sortedPage, 1));
        when(minioService.buildFileUrl("avatar-key")).thenReturn("https://cdn/avatar");

        var result = followService.getFollowers(2L, requestedPage);

        assertThat(result.getContent()).singleElement().satisfies(user -> {
            assertThat(user.getId()).isEqualTo(1L);
            assertThat(user.getUsername()).isEqualTo("follower");
            assertThat(user.getDisplayName()).isEqualTo("Follower name");
            assertThat(user.getAvatarUrl()).isEqualTo("https://cdn/avatar");
        });
    }

    @Test
    void getFollowingCapsPageSizeAtOneHundred() {
        Pageable requestedPage = PageRequest.of(0, 500);
        Pageable cappedPage = PageRequest.of(0, 100,
                org.springframework.data.domain.Sort.by(
                        org.springframework.data.domain.Sort.Order.desc("createdAt"),
                        org.springframework.data.domain.Sort.Order.desc("id")));
        when(userService.getActiveById(1L)).thenReturn(follower);
        when(followRepository.findByFollower_IdAndFollowed_Status(1L, UserStatus.ACTIVE, cappedPage))
                .thenReturn(new PageImpl<>(List.of(), cappedPage, 0));

        var result = followService.getFollowing(1L, requestedPage);

        assertThat(result.isEmpty()).isTrue();
    }

    private void stubCounts() {
        when(followRepository.countByFollowed_IdAndFollower_Status(2L, UserStatus.ACTIVE)).thenReturn(4L);
        when(followRepository.countByFollower_IdAndFollowed_Status(2L, UserStatus.ACTIVE)).thenReturn(3L);
    }
}
