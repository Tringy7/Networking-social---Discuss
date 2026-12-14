package com.discuss.discuss.service.notification;

import com.discuss.discuss.service.notification.*;

import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.Notification;
import com.discuss.discuss.enums.NotificationType;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.CommunityRepository;
import com.discuss.discuss.repository.NotificationRepository;
import com.discuss.discuss.service.media.MinioService;
import com.discuss.discuss.service.user.UserService;
import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class NotificationServiceTest {
    private final NotificationRepository repository = mock(NotificationRepository.class);
    private final UserService users = mock(UserService.class);
    private final MinioService minio = mock(MinioService.class);
    private final NotificationService notifications = new NotificationService(repository, mock(CommunityRepository.class), users, new PageMapper(), minio, mock(ApplicationEventPublisher.class));

    @Test
    void markingAnAlreadyReadNotificationIsIdempotentForItsRecipient() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        when(repository.existsByIdAndRecipientId(4L, 1L)).thenReturn(true);

        assertThat(notifications.markNotificationAsRead(4L)).isTrue();
        verify(repository).markRead(eq(4L), eq(1L), any(LocalDateTime.class));
    }

    @Test
    void cannotMarkReadWhenNotificationDoesNotBelongToRecipient() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(2L).build());

        assertThat(notifications.markNotificationAsRead(4L)).isFalse();
        verify(repository).markRead(eq(4L), eq(2L), any(LocalDateTime.class));
        verify(repository).existsByIdAndRecipientId(4L, 2L);
    }

    @Test
    void markNotificationAsReadReturnsTrueForNewlyReadNotification() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        when(repository.markRead(eq(4L), eq(1L), any())).thenReturn(1);
        assertThat(notifications.markNotificationAsRead(4L)).isTrue();
        verify(repository, never()).existsByIdAndRecipientId(anyLong(), anyLong());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void getCurrentUserNotificationsFiltersLegacyChatAndSortsNewestFirst(boolean unreadOnly) {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        var actor = User.builder().username("alice").build();
        var notification = Notification.builder().id(4L).actor(actor).type(NotificationType.POST_COMMENTED)
                .postId(8L).commentId(9L).createdAt(LocalDateTime.of(2026, 1, 1, 0, 0)).build();
        var page = new PageImpl<>(List.of(notification));
        if (unreadOnly) {
            when(repository.findByRecipientIdAndTypeNotInAndReadAtIsNull(eq(1L), anyCollection(), any(Pageable.class)))
                    .thenReturn(page);
        } else {
            when(repository.findByRecipientIdAndTypeNotIn(eq(1L), anyCollection(), any(Pageable.class)))
                    .thenReturn(page);
        }

        var result = notifications.getCurrentUserNotifications(unreadOnly, PageRequest.of(0, 10),
                List.of(NotificationType.REPORT_REVIEWED));

        assertThat(result.getContent()).singleElement().satisfies(dto -> {
            assertThat(dto.id()).isEqualTo(4L);
            assertThat(dto.actor().displayName()).isEqualTo("alice");
            assertThat(dto.actor().avatarUrl()).isNull();
            assertThat(dto.read()).isFalse();
            assertThat(dto.postId()).isEqualTo(8L);
            assertThat(dto.commentId()).isEqualTo(9L);
        });
        var expectedSort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        if (unreadOnly) {
            verify(repository).findByRecipientIdAndTypeNotInAndReadAtIsNull(eq(1L),
                    argThat(types -> types.containsAll(List.of(NotificationType.CHAT_REQUEST_RECEIVED,
                            NotificationType.CHAT_MESSAGE_RECEIVED, NotificationType.REPORT_REVIEWED))),
                    eq(PageRequest.of(0, 10, expectedSort)));
            verify(repository, never()).findByRecipientIdAndTypeNotIn(anyLong(), anyCollection(), any());
        } else {
            verify(repository).findByRecipientIdAndTypeNotIn(eq(1L),
                    argThat(types -> types.containsAll(List.of(NotificationType.CHAT_REQUEST_RECEIVED,
                            NotificationType.CHAT_MESSAGE_RECEIVED, NotificationType.REPORT_REVIEWED))),
                    eq(PageRequest.of(0, 10, expectedSort)));
            verify(repository, never()).findByRecipientIdAndTypeNotInAndReadAtIsNull(anyLong(), anyCollection(), any());
        }
    }

    @Test
    void getCurrentUserNotificationSummaryExcludesLegacyChatEvenWithoutCallerExclusions() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        var summary = mock(NotificationRepository.NotificationSummary.class);
        when(repository.summarize(eq(1L), anyCollection())).thenReturn(summary);
        assertThat(notifications.getCurrentUserNotificationSummary(null)).isSameAs(summary);
        verify(repository).summarize(eq(1L), argThat(types -> types.size() == 2
                && types.contains(NotificationType.CHAT_REQUEST_RECEIVED)
                && types.contains(NotificationType.CHAT_MESSAGE_RECEIVED)));
    }

    @Test
    void markAllNotificationsAsReadTargetsOnlyCurrentRecipient() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        notifications.markAllNotificationsAsRead();
        verify(repository).markAllRead(eq(1L), any(LocalDateTime.class));
    }

    @Test
    void deleteCurrentUserReadNotificationsTargetsOnlyCurrentRecipient() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        notifications.deleteCurrentUserReadNotifications();
        verify(repository).deleteReadNotifications(1L);
    }
}
