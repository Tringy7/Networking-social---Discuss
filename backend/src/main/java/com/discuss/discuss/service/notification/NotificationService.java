package com.discuss.discuss.service.notification;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.notification.NotificationResponseDTO.Actor;
import com.discuss.discuss.dto.notification.NotificationResponseDTO;
import com.discuss.discuss.entity.Notification;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.UserProfile;
import com.discuss.discuss.enums.NotificationType;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.CommunityRepository;
import com.discuss.discuss.repository.NotificationRepository;
import com.discuss.discuss.service.media.MinioService;
import com.discuss.discuss.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private static final List<NotificationType> LEGACY_CHAT_TYPES = List.of(
            NotificationType.CHAT_REQUEST_RECEIVED, NotificationType.CHAT_MESSAGE_RECEIVED);

    private final NotificationRepository repository;
    private final CommunityRepository communityRepository;
    private final UserService userService;
    private final PageMapper pageMapper;
    private final MinioService minioService;
    private final ApplicationEventPublisher publisher;

    @Transactional(readOnly = true)
    public PageResponseDTO<NotificationResponseDTO> getCurrentUserNotifications(boolean unreadOnly, Pageable pageable, List<NotificationType> exclude) {
        Long recipientId = userService.getCurrentUser().getId();
        Pageable newestFirst = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<Notification> page = unreadOnly
                ? repository.findByRecipientIdAndTypeNotInAndReadAtIsNull(recipientId, excludedTypes(exclude), newestFirst)
                : repository.findByRecipientIdAndTypeNotIn(recipientId, excludedTypes(exclude), newestFirst);
        return pageMapper.toResponse(page.map(this::mapNotificationToResponse));
    }

    @Transactional(readOnly = true)
    public NotificationRepository.NotificationSummary getCurrentUserNotificationSummary(List<NotificationType> exclude) {
        return repository.summarize(userService.getCurrentUser().getId(), excludedTypes(exclude));
    }

    @Transactional
    public boolean markNotificationAsRead(Long id) {
        Long recipientId = userService.getCurrentUser().getId();
        if (repository.markRead(id, recipientId, LocalDateTime.now()) > 0) {
            publisher.publishEvent(new NotificationPublisher.Changed(recipientId, null));
            return true;
        }
        return repository.existsByIdAndRecipientId(id, recipientId);
    }

    @Transactional
    public void markAllNotificationsAsRead() {
        Long recipientId = userService.getCurrentUser().getId();
        if (repository.markAllRead(recipientId, LocalDateTime.now()) > 0) {
            publisher.publishEvent(new NotificationPublisher.Changed(recipientId, null));
        }
    }

    @Transactional
    public void deleteCurrentUserReadNotifications() {
        Long recipientId = userService.getCurrentUser().getId();
        if (repository.deleteReadNotifications(recipientId) > 0) {
            publisher.publishEvent(new NotificationPublisher.Changed(recipientId, null));
        }
    }

    @Transactional
    public boolean deleteNotification(Long id) {
        Long recipientId = userService.getCurrentUser().getId();
        if (repository.deleteByIdAndRecipientId(id, recipientId) > 0) {
            publisher.publishEvent(new NotificationPublisher.Changed(recipientId, null));
            return true;
        }
        return false;
    }

    private List<NotificationType> excludedTypes(List<NotificationType> exclude) {
        EnumSet<NotificationType> types = EnumSet.copyOf(LEGACY_CHAT_TYPES);
        if (exclude != null) types.addAll(exclude);
        return List.copyOf(types);
    }

    private NotificationResponseDTO mapNotificationToResponse(Notification notification) {
        User actor = notification.getActor();
        UserProfile profile = actor.getProfile();
        String displayName = profile == null ? null : profile.getDisplayName();
        String avatar = profile == null ? null : profile.getAvatar();
        Actor actorResponse = new NotificationResponseDTO.Actor(actor.getUsername(),
                displayName == null || displayName.isBlank() ? actor.getUsername() : displayName,
                avatar == null ? null : minioService.buildFileUrl(avatar));
        String communityAvatarUrl = null;
        if (notification.getCommunityName() != null && !notification.getCommunityName().isBlank()) {
            communityAvatarUrl = communityRepository.findByName(notification.getCommunityName())
                    .map(community -> community.getInfo() == null ? null : minioService.buildFileUrl(community.getInfo().getAvatar()))
                    .orElse(null);
        }
        return new NotificationResponseDTO(notification.getId(), notification.getType(), actorResponse,
                notification.getPostId(), notification.getCommentId(), notification.getReadAt() != null,
                notification.getCreatedAt(), notification.getCommunityName(), notification.getReportId(),
                notification.getReportTargetType(), notification.getReportStatus(), communityAvatarUrl);
    }
}
