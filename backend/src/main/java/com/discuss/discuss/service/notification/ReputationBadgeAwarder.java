package com.discuss.discuss.service.notification;

import com.discuss.discuss.entity.Comment;
import com.discuss.discuss.entity.Post;
import com.discuss.discuss.repository.UserProfileRepository;
import com.discuss.discuss.service.user.UserReputationService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;

/**
 * Watches votes in the background. When an author's reputation first reaches the badge threshold,
 * the badge is claimed once and a congratulation notification is queued.
 */
@Component
@RequiredArgsConstructor
@Slf4j
class ReputationBadgeAwarder {
    private final EntityManager entities;
    private final UserReputationService reputation;
    private final UserProfileRepository profiles;
    private final NotificationEvents notificationEvents;

    @TransactionalEventListener(classes = NotificationEvents.PostVoted.class, phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onPostVoted(NotificationEvents.PostVoted event) {
        Post post = entities.find(Post.class, event.postId());
        if (post != null) {
            awardIfEarned(post.getUser().getId());
        }
    }

    @TransactionalEventListener(classes = NotificationEvents.CommentVoted.class, phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onCommentVoted(NotificationEvents.CommentVoted event) {
        Comment comment = entities.find(Comment.class, event.commentId());
        if (comment != null) {
            awardIfEarned(comment.getUser().getId());
        }
    }

    private void awardIfEarned(Long authorId) {
        try {
            if (reputation.getReputation(authorId).hasReputationBadge()
                    && profiles.claimReputationBadge(authorId, LocalDateTime.now()) == 1) {
                notificationEvents.enqueueReputationBadgeNotification(authorId);
            }
        } catch (RuntimeException failure) {
            log.warn("Reputation badge check failed for user {} ({})", authorId, failure.getClass().getSimpleName());
        }
    }
}
