package com.discuss.discuss.controller.notification;

import com.discuss.discuss.dto.common.ApiResponse;
import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.notification.NotificationResponseDTO;
import com.discuss.discuss.enums.NotificationType;
import com.discuss.discuss.repository.NotificationRepository.NotificationSummary;
import com.discuss.discuss.service.notification.NotificationService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    public record UnreadCountResponse(long unreadCount, long totalCount, Long latestId, LocalDateTime lastReadAt) {}

    @GetMapping
    public ResponseEntity<PageResponseDTO<NotificationResponseDTO>> getCurrentUserNotifications(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(required = false) List<NotificationType> exclude,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(notificationService.getCurrentUserNotifications(unreadOnly, pageable, exclude));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<UnreadCountResponse> countCurrentUserUnreadNotifications(@RequestParam(required = false) List<NotificationType> exclude) {
        NotificationSummary summary = notificationService.getCurrentUserNotificationSummary(exclude);
        Long unread = summary.getUnreadCount();
        return ResponseEntity.ok(new UnreadCountResponse(unread == null ? 0 : unread,
                summary.getTotalCount(), summary.getLatestId(), summary.getLastReadAt()));
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse> markNotificationAsRead(@PathVariable @Positive Long notificationId) {
        if (!notificationService.markNotificationAsRead(notificationId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Notification not found"));
        }
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllNotificationsAsRead() {
        notificationService.markAllNotificationsAsRead();
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/read")
    public ResponseEntity<Void> deleteCurrentUserReadNotifications() {
        notificationService.deleteCurrentUserReadNotifications();
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{notificationId:\\d+}")
    public ResponseEntity<ApiResponse> deleteNotification(@PathVariable @Positive Long notificationId) {
        if (!notificationService.deleteNotification(notificationId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Notification not found"));
        }
        return ResponseEntity.noContent().build();
    }
}
