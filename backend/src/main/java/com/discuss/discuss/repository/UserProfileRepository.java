package com.discuss.discuss.repository;

import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUser(User user);

    /** Atomically claims the one-time badge award; returns 1 only for the caller that claimed it. */
    @Modifying(clearAutomatically = true)
    @Query("update UserProfile p set p.reputationBadgeAwardedAt = :now "
            + "where p.user.id = :userId and p.reputationBadgeAwardedAt is null")
    int claimReputationBadge(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
