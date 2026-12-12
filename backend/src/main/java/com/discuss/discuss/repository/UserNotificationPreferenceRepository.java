package com.discuss.discuss.repository;

import com.discuss.discuss.entity.UserNotificationPreference;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserNotificationPreferenceRepository extends JpaRepository<UserNotificationPreference, Long> {
    @Modifying
    @Query(value = """
            insert into user_notification_preferences (user_id, new_follower_enabled, created_at, updated_at)
            values (:userId, :enabled, :updatedAt, :updatedAt)
            on duplicate key update new_follower_enabled = :enabled, updated_at = :updatedAt
            """, nativeQuery = true)
    void saveNewFollowerPreference(@Param("userId") Long userId, @Param("enabled") boolean enabled,
                                   @Param("updatedAt") LocalDateTime updatedAt);
}
