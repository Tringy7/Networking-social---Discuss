package com.discuss.discuss.controller.user;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.user.FollowSummaryResponseDTO;
import com.discuss.discuss.dto.user.FollowUserResponseDTO;
import com.discuss.discuss.service.user.UserFollowService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserFollowController {
    private final UserFollowService userFollowService;

    @PostMapping("/{userId}/follow")
    public ResponseEntity<FollowSummaryResponseDTO> follow(@PathVariable @Positive Long userId) {
        return ResponseEntity.ok(userFollowService.follow(userId));
    }

    @DeleteMapping("/{userId}/follow")
    public ResponseEntity<FollowSummaryResponseDTO> unfollow(@PathVariable @Positive Long userId) {
        return ResponseEntity.ok(userFollowService.unfollow(userId));
    }

    @GetMapping("/{userId}/follow-status")
    public ResponseEntity<FollowSummaryResponseDTO> getSummary(@PathVariable @Positive Long userId) {
        return ResponseEntity.ok(userFollowService.getSummary(userId));
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<PageResponseDTO<FollowUserResponseDTO>> getFollowers(
            @PathVariable @Positive Long userId, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(userFollowService.getFollowers(userId, pageable));
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<PageResponseDTO<FollowUserResponseDTO>> getFollowing(
            @PathVariable @Positive Long userId, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(userFollowService.getFollowing(userId, pageable));
    }
}
