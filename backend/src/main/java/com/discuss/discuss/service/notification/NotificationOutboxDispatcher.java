package com.discuss.discuss.service.notification;

import com.discuss.discuss.config.logging.NotificationSqlLogFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC.MDCCloseable;
import org.slf4j.MDC;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.concurrent.ScheduledFuture;

@Component
@RequiredArgsConstructor
@Slf4j
class NotificationOutboxDispatcher {
    private final NotificationOutboxWorker worker;
    private final TaskScheduler scheduler;

    private ScheduledFuture<?> scheduled;
    private Instant scheduledAt;
    private long generation;
    private boolean running;

    @TransactionalEventListener(classes = NotificationEvents.Queued.class, phase = TransactionPhase.AFTER_COMMIT)
    public void scheduleOnOutboxEventCommitted() {
        scheduleOutboxDispatch(Instant.now());
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(initialDelayString = "${app.notifications.recovery-delay-ms:300000}",
            fixedDelayString = "${app.notifications.recovery-delay-ms:300000}")
    public void recoverPendingNotificationEvents() {
        scheduleOutboxDispatch(Instant.now());
    }

    private synchronized void scheduleOutboxDispatch(Instant at) {
        if (scheduledAt != null && !at.isBefore(scheduledAt)) {
            return;
        }
        if (running) {
            scheduledAt = at;
            return;
        }
        if (scheduled != null) {
            scheduled.cancel(false);
        }
        long ticket = ++generation;
        try {
            scheduled = scheduler.schedule(() -> dispatchDueNotificationEvents(ticket), at);
            scheduledAt = at;
        } catch (TaskRejectedException rejected) {
            scheduled = null;
            scheduledAt = null;
            log.debug("Notification dispatch could not be scheduled; saved events remain pending", rejected);
        }
    }

    private void dispatchDueNotificationEvents(long ticket) {
        synchronized (this) {
            if (ticket != generation) {
                return;
            }
            scheduled = null;
            scheduledAt = null;
            running = true;
        }
        try (MDCCloseable ignored = MDC.putCloseable(NotificationSqlLogFilter.WORKER_CONTEXT, "true")) {
            worker.processDueNotificationEvents().ifPresent(next -> {
                Duration wait = Duration.between(LocalDateTime.now(), next);
                scheduleOutboxDispatch(Instant.now().plus(wait.isNegative() ? Duration.ZERO : wait));
            });
        } catch (RuntimeException failure) {
            log.warn("Notification dispatch failed; pending events will be recovered", failure);
        } finally {
            synchronized (this) {
                running = false;
                Instant next = scheduledAt;
                scheduledAt = null;
                if (next != null) {
                    scheduleOutboxDispatch(next);
                }
            }
        }
    }
}
