package com.discuss.discuss.repository;

import com.discuss.discuss.entity.UserFollow;
import com.discuss.discuss.enums.UserStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserFollowRepository extends JpaRepository<UserFollow, Long> {

    boolean existsByFollower_IdAndFollowed_Id(Long followerId, Long followedId);

    Optional<UserFollow> findByFollower_IdAndFollowed_Id(Long followerId, Long followedId);

    long countByFollowed_IdAndFollower_Status(Long followedId, UserStatus followerStatus);

    long countByFollower_IdAndFollowed_Status(Long followerId, UserStatus followedStatus);

    @EntityGraph(attributePaths = {"follower", "follower.profile"})
    Page<UserFollow> findByFollowed_IdAndFollower_Status(
            Long followedId,
            UserStatus followerStatus,
            Pageable pageable);

    @EntityGraph(attributePaths = {"followed", "followed.profile"})
    Page<UserFollow> findByFollower_IdAndFollowed_Status(
            Long followerId,
            UserStatus followedStatus,
            Pageable pageable);
}
