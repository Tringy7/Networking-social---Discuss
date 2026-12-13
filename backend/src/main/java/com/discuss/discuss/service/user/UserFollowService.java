package com.discuss.discuss.service.user;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.user.FollowSummaryResponseDTO;
import com.discuss.discuss.dto.user.FollowUserResponseDTO;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.UserFollow;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.exception.follow.FollowErrorCode;
import com.discuss.discuss.exception.follow.FollowException;
import com.discuss.discuss.exception.user.UserException;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.UserFollowRepository;
import com.discuss.discuss.service.media.MinioService;
import com.discuss.discuss.service.notification.NotificationEvents;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserFollowService {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserService userService;
    private final UserFollowRepository followRepository;
    private final PageMapper pageMapper;
    private final MinioService minioService;
    private final NotificationEvents notificationEvents;

    @Transactional
    public FollowSummaryResponseDTO follow(Long followedId) {
        User follower = userService.getCurrentUser();
        User followed = getActiveFollowTarget(followedId);
        if (follower.getId().equals(followed.getId())) {
            throw new FollowException(FollowErrorCode.INVALID_FOLLOW_TARGET);
        }

        if (!followRepository.existsByFollower_IdAndFollowed_Id(follower.getId(), followed.getId())) {
            UserFollow follow = UserFollow.builder()
                    .follower(follower)
                    .followed(followed)
                    .build();

            try {
                followRepository.saveAndFlush(follow);
                notificationEvents.enqueueUserFollowedNotification(follower.getId(), followed.getId());
            } catch (DataIntegrityViolationException exception) {
                // A concurrent request may have created this relation after the existence check.
                if (!followRepository.existsByFollower_IdAndFollowed_Id(follower.getId(), followed.getId())) {
                    throw exception;
                }
            }
        }

        return buildSummary(followed, follower);
    }

    @Transactional
    public FollowSummaryResponseDTO unfollow(Long followedId) {
        User follower = userService.getCurrentUser();
        User followed = getActiveFollowTarget(followedId);

        followRepository.findByFollower_IdAndFollowed_Id(follower.getId(), followed.getId())
                .ifPresent(followRepository::delete);

        return buildSummary(followed, follower);
    }

    @Transactional(readOnly = true)
    public FollowSummaryResponseDTO getSummary(Long userId) {
        User followed = getActiveFollowTarget(userId);
        User viewer = userService.getCurrentUserOrNull();

        return buildSummary(followed, viewer);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<FollowUserResponseDTO> getFollowers(Long userId, Pageable pageable) {
        getActiveFollowTarget(userId);
        Pageable pageRequest = createStablePageRequest(pageable);
        Page<UserFollow> followPage = followRepository.findByFollowed_IdAndFollower_Status(
                userId, UserStatus.ACTIVE, pageRequest);

        return pageMapper.toResponse(followPage.map(follow -> toFollowUserResponse(follow.getFollower())));
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<FollowUserResponseDTO> getFollowing(Long userId, Pageable pageable) {
        getActiveFollowTarget(userId);
        Pageable pageRequest = createStablePageRequest(pageable);
        Page<UserFollow> followPage = followRepository.findByFollower_IdAndFollowed_Status(
                userId, UserStatus.ACTIVE, pageRequest);

        return pageMapper.toResponse(followPage.map(follow -> toFollowUserResponse(follow.getFollowed())));
    }

    private FollowSummaryResponseDTO buildSummary(User followed, User viewer) {
        boolean isFollowing = viewer != null
                && !viewer.getId().equals(followed.getId())
                && followRepository.existsByFollower_IdAndFollowed_Id(viewer.getId(), followed.getId());

        long followerCount = followRepository.countByFollowed_IdAndFollower_Status(
                followed.getId(), UserStatus.ACTIVE);
        long followingCount = followRepository.countByFollower_IdAndFollowed_Status(
                followed.getId(), UserStatus.ACTIVE);

        return new FollowSummaryResponseDTO(isFollowing, followerCount, followingCount);
    }

    private FollowUserResponseDTO toFollowUserResponse(User user) {
        var profile = user.getProfile();
        String displayName = profile == null || profile.getDisplayName() == null
                || profile.getDisplayName().isBlank()
                ? user.getUsername()
                : profile.getDisplayName();
        String avatarUrl = profile == null ? null : minioService.buildFileUrl(profile.getAvatar());

        return new FollowUserResponseDTO(user.getId(), user.getUsername(), displayName, avatarUrl);
    }

    private User getActiveFollowTarget(Long userId) {
        try {
            return userService.getActiveById(userId);
        } catch (UserException exception) {
            throw new FollowException(FollowErrorCode.FOLLOW_TARGET_NOT_FOUND, exception);
        }
    }

    private Pageable createStablePageRequest(Pageable pageable) {
        Sort stableSort = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
        int pageSize = Math.min(pageable.getPageSize(), MAX_PAGE_SIZE);

        return PageRequest.of(pageable.getPageNumber(), pageSize, stableSort);
    }
}
