package com.discuss.discuss.dto.notification;

import com.discuss.discuss.enums.NotificationType;
import com.discuss.discuss.enums.ReportStatus;
import com.discuss.discuss.enums.ReportTargetType;
import java.time.LocalDateTime;

public record NotificationResponseDTO(
        Long id,
        NotificationType type,
        Actor actor,
        Long postId,
        Long commentId,
        boolean read,
        LocalDateTime createdAt,
        String communityName,
        Long reportId,
        ReportTargetType reportTargetType,
        ReportStatus reportStatus,
        String communityAvatarUrl
) {
    public NotificationResponseDTO(
            Long id, NotificationType type, Actor actor, Long postId, Long commentId,
            boolean read, LocalDateTime createdAt, String communityName, Long reportId,
            ReportTargetType reportTargetType, ReportStatus reportStatus) {
        this(id, type, actor, postId, commentId, read, createdAt, communityName, reportId, reportTargetType, reportStatus, null);
    }

    public record Actor(String username, String displayName, String avatarUrl) {}
}
