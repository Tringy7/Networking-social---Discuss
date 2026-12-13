package com.discuss.discuss.service.auth;

import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.repository.UserProfileRepository;
import com.discuss.discuss.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Removes local accounts that remain unverified for more than 24 hours. */
@Component
@RequiredArgsConstructor
@Slf4j
public class PendingAccountCleanup {

    private static final int PENDING_ACCOUNT_HOURS = 24;

    private final UserRepository users;
    private final UserProfileRepository profiles;

    @Scheduled(
            fixedDelayString = "${app.auth.pending-account-cleanup-interval-ms:3600000}",
            initialDelayString = "${app.auth.pending-account-cleanup-initial-delay-ms:60000}"
    )
    @Transactional
    public void deleteExpiredPendingAccounts() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(PENDING_ACCOUNT_HOURS);
        List<User> expiredUsers = users.findAllByStatusAndUpdatedAtBefore(UserStatus.PENDING, cutoff);
        if (expiredUsers.isEmpty()) return;

        for (User user : expiredUsers) {
            // Registration creates a profile before email verification, so remove it first.
            profiles.findByUser(user).ifPresent(profiles::delete);
        }
        users.deleteAll(expiredUsers);
        log.info("Deleted {} unverified accounts older than {} hours", expiredUsers.size(), PENDING_ACCOUNT_HOURS);
    }
}
