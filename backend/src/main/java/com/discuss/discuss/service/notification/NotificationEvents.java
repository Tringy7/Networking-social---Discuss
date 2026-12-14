package com.discuss.discuss.service.notification;

import com.discuss.discuss.dto.comment.CommentResponseDTO;
import com.discuss.discuss.dto.post.PostResponseDTO;
import com.discuss.discuss.entity.Comment;
import com.discuss.discuss.entity.OutboxEvent;
import com.discuss.discuss.entity.Post;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.repository.OutboxEventRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class NotificationEvents {
    private final OutboxEventRepository repository;
    private final ApplicationEventPublisher publisher;

    record Queued() {
    }

    public record CommunityPostCreated(String communityName, Long postId) {
    }

    public record PostVoted(Long postId, String communityName, long voteScore) {
    }

    public record PostUpdated(Long postId, String communityName, PostResponseDTO post) {
    }

    public record PostPinned(Long postId, String communityName, boolean pinned) {
    }

    public record PostDeleted(Long postId, String communityName) {
    }

    public record PostRestored(Long postId, String communityName, PostResponseDTO post) {
    }

    public record CommentUpserted(String eventType, Long postId, String communityName, long commentCount,
            CommentResponseDTO comment) {
    }

    public record CommentVoted(Long postId, String communityName, Long commentId, long voteScore) {
    }

    public record CommentDeleted(Long postId, String communityName, Long commentId, long commentCount) {
    }

    public void publishPostVoted(Post post, long voteScore) {
        publisher.publishEvent(new PostVoted(post.getId(), post.getCommunity().getName(), voteScore));
    }

    public void publishPostUpdated(Post post, PostResponseDTO sanitizedPost) {
        publisher.publishEvent(new PostUpdated(post.getId(), post.getCommunity().getName(), sanitizedPost));
    }

    public void publishPostPinned(Post post, boolean pinned) {
        publisher.publishEvent(new PostPinned(post.getId(), post.getCommunity().getName(), pinned));
    }

    public void publishPostDeleted(Post post) {
        publisher.publishEvent(new PostDeleted(post.getId(), post.getCommunity().getName()));
    }

    public void publishPostRestored(Post post, PostResponseDTO sanitizedPost) {
        publisher.publishEvent(new PostRestored(post.getId(), post.getCommunity().getName(), sanitizedPost));
    }

    public void publishCommentCreated(Post post, long commentCount, CommentResponseDTO sanitizedComment) {
        publisher.publishEvent(new CommentUpserted("comment.created", post.getId(), post.getCommunity().getName(),
                commentCount, sanitizedComment));
    }

    public void publishCommentUpdated(Post post, long commentCount, CommentResponseDTO sanitizedComment) {
        publisher.publishEvent(new CommentUpserted("comment.updated", post.getId(), post.getCommunity().getName(),
                commentCount, sanitizedComment));
    }

    public void publishCommentVoted(Post post, Long commentId, long voteScore) {
        publisher.publishEvent(new CommentVoted(post.getId(), post.getCommunity().getName(), commentId, voteScore));
    }

    public void publishCommentDeleted(Post post, Long commentId, long commentCount) {
        publisher.publishEvent(new CommentDeleted(post.getId(), post.getCommunity().getName(), commentId, commentCount));
    }

    public void enqueuePostCreatedNotification(Post post) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.POST_CREATED, post.getUser().getId())
                .postId(post.getId()).communityId(post.getCommunity().getId()).build());
        publisher.publishEvent(new CommunityPostCreated(post.getCommunity().getName(), post.getId()));
    }

    public void enqueueCommentCreatedNotification(Comment comment) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.COMMENT_CREATED, comment.getUser().getId())
                .postId(comment.getPost().getId()).commentId(comment.getId()).build());
    }

    public void enqueueReportSubmittedNotification(Long actorId, Long reportId, ReportTargetType type,
            Long communityId) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.REPORT_SUBMITTED, actorId)
                .reportId(reportId).reportTargetType(type).communityId(communityId).build());
    }

    public void enqueueReportReviewedNotification(Long actorId, Long reportId, ReportTargetType type, Long reporterId,
            ReportStatus status) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.REPORT_REVIEWED, actorId)
                .reportId(reportId).reportTargetType(type).reporterId(reporterId).reportStatus(status).build());
    }

    public void enqueueCommunityMembershipNotification(NotificationEventType type, Long applicantId, Long communityId) {
        saveAndSignalOutboxEvent(newOutboxEvent(type, applicantId).communityId(communityId).build());
    }

    public void enqueueUserFollowedNotification(Long followerId, Long followedId) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.USER_FOLLOWED, followerId)
                .targetUserId(followedId).build());
    }

    public void enqueueCommunityLockedNotification(Long adminId, Long communityId, Long ownerId) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.COMMUNITY_LOCKED, adminId)
                .communityId(communityId).warningRecipientId(ownerId).build());
    }

    public void enqueueCommunityUnlockedNotification(Long adminId, Long communityId, Long ownerId) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.COMMUNITY_UNLOCKED, adminId)
                .communityId(communityId).warningRecipientId(ownerId).build());
    }

    public void enqueueReputationBadgeNotification(Long userId) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.REPUTATION_BADGE_EARNED, userId)
                .targetUserId(userId).build());
    }

    private OutboxEvent.OutboxEventBuilder newOutboxEvent(NotificationEventType type, Long actorId) {
        LocalDateTime now = LocalDateTime.now();
        return OutboxEvent.builder().eventType(type).actorId(actorId).status(OutboxStatus.PENDING)
                .createdAt(now).nextAttemptAt(now);
    }

    public void enqueueReportWarningNotification(Long adminId, Long reportId, ReportTargetType type, Long recipientId,
            Long postId, Long communityId) {
        saveAndSignalOutboxEvent(newOutboxEvent(NotificationEventType.REPORT_WARNING, adminId)
                .reportId(reportId).reportTargetType(type).reportStatus(ReportStatus.RESOLVED)
                .warningRecipientId(recipientId).postId(postId).communityId(communityId).build());
    }

    private void saveAndSignalOutboxEvent(OutboxEvent event) {
        repository.save(event);
        publisher.publishEvent(new Queued());
    }
}
