package com.discuss.discuss.schedule;

import com.discuss.discuss.repository.AuthSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Removes inactive session records after refresh-token cleanup and a retention window. */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthSessionCleanupSchedule {

    private final AuthSessionRepository sessions;

    @Scheduled(
            fixedDelayString = "${app.auth.session-cleanup-interval-ms:3600000}",
            initialDelayString = "${app.auth.session-cleanup-initial-delay-ms:120000}"
    )
    @Transactional
    public void deleteInactiveSessions() {
        Instant cutoff = Instant.now().minusSeconds(14L * 24 * 60 * 60);
        int deleted = sessions.deleteInactiveWithoutRefreshTokensBefore(cutoff);
        if (deleted > 0) log.info("Deleted {} revoked or expired auth-session records", deleted);
    }
}
