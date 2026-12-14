package com.discuss.discuss.schedule;

import com.discuss.discuss.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Removes revoked and expired refresh-token records after a short retention window. */
@Component
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenCleanupSchedule {

    private final RefreshTokenRepository refreshTokens;

    @Scheduled(
            fixedDelayString = "${app.auth.refresh-token-cleanup-interval-ms:3600000}",
            initialDelayString = "${app.auth.refresh-token-cleanup-initial-delay-ms:60000}"
    )
    @Transactional
    public void deleteRevokedOrExpiredRefreshTokens() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        int deleted = refreshTokens.deleteRevokedOrExpiredBefore(cutoff);
        if (deleted > 0) log.info("Deleted {} revoked or expired refresh-token records", deleted);
    }
}
