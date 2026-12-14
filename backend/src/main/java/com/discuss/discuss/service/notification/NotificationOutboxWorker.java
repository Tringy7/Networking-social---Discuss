package com.discuss.discuss.service.notification;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.post.PostException;
import com.discuss.discuss.repository.CommunityMemberRepository;
import com.discuss.discuss.repository.NotificationRepository;
import com.discuss.discuss.repository.OutboxEventRepository;
import com.discuss.discuss.service.post.PostSupport;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@Slf4j
public class NotificationOutboxWorker {
    private static final int BATCH_SIZE = 25;
    private static final int MAX_ATTEMPTS = 5;

    private final OutboxEventRepository events;
    private final NotificationRepository notifications;
    private final CommunityMemberRepository memberships;
    private final EntityManager entities;
    private final PostSupport postSupport;
    private final TransactionTemplate transaction;
    private final ApplicationEventPublisher publisher;

    public NotificationOutboxWorker(OutboxEventRepository events, NotificationRepository notifications,
                                    CommunityMemberRepository memberships, EntityManager entities,
                                    PostSupport postSupport, PlatformTransactionManager transactionManager,
                                    ApplicationEventPublisher publisher) {
        this.events = events;
        this.notifications = notifications;
        this.memberships = memberships;
        this.entities = entities;
        this.postSupport = postSupport;
        this.transaction = new TransactionTemplate(transactionManager);
        this.publisher = publisher;
    }

    Optional<LocalDateTime> processDueNotificationEvents() {
        List<Long> ids = events.findDueIds(OutboxStatus.PENDING, LocalDateTime.now(), PageRequest.of(0, BATCH_SIZE));
        for (Long id : ids) {
            try {
                transaction.executeWithoutResult(ignored -> processNotificationEvent(id));
            } catch (RuntimeException failure) {
                log.warn("Notification event {} failed ({})", id, failure.getClass().getSimpleName());
                transaction.executeWithoutResult(ignored -> recordNotificationEventFailure(id, failure));
            }
        }
        if (ids.size() == BATCH_SIZE) {
            return Optional.of(LocalDateTime.now());
        }
        return events.findNextAttempts(OutboxStatus.PENDING, PageRequest.of(0, 1)).stream().findFirst();
    }

    private void processNotificationEvent(Long id) {
        OutboxEvent event = lockDueNotificationEvent(id);
        if (event == null) {
            return;
        }
        switch (event.getEventType()) {
            case CHAT_REQUESTED, CHAT_MESSAGE_SENT -> { /* Complete legacy events without publishing. */ }
            case POST_CREATED -> notifyCommunityMembersOfNewPost(event);
            case COMMENT_CREATED -> notifyCommentRecipient(event);
            case REPORT_SUBMITTED -> notifyReportSubmitted(event);
            case REPORT_REVIEWED -> saveRecipientNotification(event, event.getReporterId(), NotificationType.REPORT_REVIEWED, null);
            case REPORT_WARNING -> notifyReportWarning(event);
            case COMMUNITY_LOCKED -> {
                Community community = entities.find(Community.class, event.getCommunityId());
                if (community != null) {
                    saveRecipientNotification(event, event.getWarningRecipientId(), NotificationType.COMMUNITY_LOCKED, community.getName());
                }
            }
            case COMMUNITY_UNLOCKED -> {
                Community community = entities.find(Community.class, event.getCommunityId());
                if (community != null) {
                    saveRecipientNotification(event, event.getWarningRecipientId(), NotificationType.COMMUNITY_UNLOCKED, community.getName());
                }
            }
            case COMMUNITY_JOINED -> notifyMembershipDecision(event,
                    NotificationType.COMMUNITY_JOIN_CONFIRMED, NotificationType.COMMUNITY_MEMBER_JOINED);
            case COMMUNITY_JOIN_REQUESTED -> notifyMembershipDecision(event,
                    NotificationType.COMMUNITY_JOIN_REQUEST_SENT, NotificationType.COMMUNITY_JOIN_REQUEST_RECEIVED);
            case COMMUNITY_JOIN_APPROVED -> notifyMembershipDecision(event,
                    NotificationType.COMMUNITY_JOIN_APPROVED, NotificationType.COMMUNITY_MEMBER_JOINED);
            case COMMUNITY_JOIN_REJECTED -> notifyMembershipDecision(event, NotificationType.COMMUNITY_JOIN_REJECTED, null);
            case USER_FOLLOWED -> notifyNewFollower(event);
            case REPUTATION_BADGE_EARNED -> notifyReputationBadge(event);
        }
        event.setStatus(OutboxStatus.COMPLETED);
        event.setProcessedAt(LocalDateTime.now());
        event.setLastError(null);
    }

    private void notifyCommunityMembersOfNewPost(OutboxEvent event) {
        Post post = entities.find(Post.class, event.getPostId());
        if (!isPostPublishedInActiveCommunity(post)) {
            return;
        }
        Community community = post.getCommunity();
        List<Long> recipients = memberships.findNotificationRecipientIds(
                event.getCommunityId(), MembershipStatus.ACTIVE, event.getActorId());
        for (Long recipient : recipients) {
            saveRecipientNotification(event, recipient, NotificationType.COMMUNITY_POST_CREATED, community.getName());
        }
    }

    private void notifyCommentRecipient(OutboxEvent event) {
        Comment comment = entities.find(Comment.class, event.getCommentId());
        if (comment == null || comment.getStatus() != CommentStatus.VISIBLE || !isPostPublishedInActiveCommunity(comment.getPost())) {
            return;
        }
        Post post = comment.getPost();
        Map<Long, NotificationType> recipients = new HashMap<>();
        recipients.put(post.getUser().getId(), NotificationType.POST_COMMENTED);
        if (comment.getParentComment() != null) {
            recipients.put(comment.getParentComment().getUser().getId(), NotificationType.COMMENT_REPLIED);
        }
        recipients.remove(event.getActorId());
        recipients.forEach((recipient, type) -> {
            User user = entities.find(User.class, recipient);
            if (user != null && user.getStatus() == UserStatus.ACTIVE && canRecipientReadPost(post, user)) {
                saveRecipientNotification(event, recipient, type, post.getCommunity().getName());
            }
        });
    }

    private void notifyReportSubmitted(OutboxEvent event) {
        Community community = event.getCommunityId() == null ? null : entities.find(Community.class, event.getCommunityId());
        if (event.getReportTargetType() == ReportTargetType.COMMUNITY || event.getReportTargetType() == ReportTargetType.MESSAGE) {
            List<Long> admins = entities.createQuery("""
                    select u.id from User u where u.role = :role and u.status = :status and u.id <> :actor
                    """, Long.class).setParameter("role", UserRole.ADMIN).setParameter("status", UserStatus.ACTIVE)
                    .setParameter("actor", event.getActorId()).getResultList();
            admins.forEach(admin -> saveRecipientNotification(event, admin, NotificationType.REPORT_SUBMITTED, null));
        } else if (community != null && community.getStatus() == CommunityStatus.ACTIVE) {
            memberships.findStaffNotificationRecipientIds(community.getId(), MembershipStatus.ACTIVE, UserStatus.ACTIVE,
                            List.of(CommunityRole.OWNER, CommunityRole.MODERATOR), event.getActorId())
                    .forEach(recipient -> saveRecipientNotification(event, recipient, NotificationType.REPORT_SUBMITTED, community.getName()));
        }
    }

    private void notifyMembershipDecision(OutboxEvent event, NotificationType applicantType, NotificationType staffType) {
        Community community = entities.find(Community.class, event.getCommunityId());
        if (community == null || community.getStatus() != CommunityStatus.ACTIVE) {
            return;
        }
        saveRecipientNotification(event, event.getActorId(), applicantType, community.getName());
        if (staffType != null) {
            memberships.findStaffNotificationRecipientIds(community.getId(), MembershipStatus.ACTIVE, UserStatus.ACTIVE,
                            List.of(CommunityRole.OWNER, CommunityRole.MODERATOR), event.getActorId())
                    .forEach(recipient -> saveRecipientNotification(event, recipient, staffType, community.getName()));
        }
    }

    private void notifyReportWarning(OutboxEvent event) {
        Community community = entities.find(Community.class, event.getCommunityId());
        saveRecipientNotification(event, event.getWarningRecipientId(), NotificationType.REPORT_WARNING,
                community == null ? null : community.getName());
    }

    private void notifyNewFollower(OutboxEvent event) {
        User recipient = entities.find(User.class, event.getTargetUserId());
        User actor = entities.find(User.class, event.getActorId());
        if (recipient == null || actor == null || recipient.getStatus() != UserStatus.ACTIVE
                || actor.getStatus() != UserStatus.ACTIVE || recipient.getId().equals(actor.getId())) {
            return;
        }
        List<Boolean> preferences = entities.createQuery("""
                select preference.newFollowerEnabled from UserNotificationPreference preference
                where preference.user.id = :userId
                """, Boolean.class).setParameter("userId", recipient.getId()).getResultList();
        if (!preferences.isEmpty() && !preferences.get(0)) {
            return;
        }
        saveRecipientNotification(event, recipient.getId(), NotificationType.NEW_FOLLOWER, null);
    }

    private void notifyReputationBadge(OutboxEvent event) {
        User recipient = entities.find(User.class, event.getTargetUserId());
        if (recipient == null || recipient.getStatus() != UserStatus.ACTIVE) {
            return;
        }
        saveRecipientNotification(event, recipient.getId(), NotificationType.REPUTATION_BADGE_EARNED, null);
    }

    private void saveRecipientNotification(OutboxEvent event, Long recipient, NotificationType type, String communityName) {
        Notification notification = notifications.save(Notification.builder()
                .eventId(event.getId()).recipientId(recipient)
                .actor(entities.getReference(User.class, event.getActorId())).type(type)
                .postId(event.getPostId()).commentId(event.getCommentId()).communityName(communityName)
                .reportId(event.getReportId()).reportTargetType(event.getReportTargetType())
                .reportStatus(event.getReportStatus()).build());
        publisher.publishEvent(new NotificationPublisher.Changed(recipient, notification.getId()));
    }

    private boolean isPostPublishedInActiveCommunity(Post post) {
        return post != null && post.getStatus() == PostStatus.PUBLISHED
                && post.getCommunity().getStatus() == CommunityStatus.ACTIVE;
    }

    private boolean canRecipientReadPost(Post post, User user) {
        try {
            postSupport.requireRead(post, user);
            return true;
        } catch (PostException denied) {
            return false;
        }
    }

    private OutboxEvent lockDueNotificationEvent(Long id) {
        OutboxEvent event = entities.find(OutboxEvent.class, id, LockModeType.PESSIMISTIC_WRITE);
        return event != null && event.getStatus() == OutboxStatus.PENDING
                && !event.getNextAttemptAt().isAfter(LocalDateTime.now()) ? event : null;
    }

    private void recordNotificationEventFailure(Long id, RuntimeException failure) {
        OutboxEvent event = lockDueNotificationEvent(id);
        if (event == null) {
            return;
        }
        int attempts = event.getAttemptCount() + 1;
        event.setAttemptCount(attempts);
        event.setLastError(failure.getClass().getSimpleName());
        if (attempts >= MAX_ATTEMPTS) {
            event.setStatus(OutboxStatus.FAILED);
        } else {
            event.setNextAttemptAt(LocalDateTime.now().plusSeconds(5L << (attempts - 1)));
        }
    }
}
