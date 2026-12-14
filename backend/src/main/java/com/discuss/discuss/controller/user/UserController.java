package com.discuss.discuss.controller.user;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.community.CommunityPreviewResponseDTO;
import com.discuss.discuss.dto.user.PublicUserProfileResponseDTO;
import com.discuss.discuss.dto.user.UserInfoResponseDTO;
import com.discuss.discuss.service.community.CommunityService;
import com.discuss.discuss.service.user.PublicUserProfileService;
import com.discuss.discuss.service.user.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserProfileService userProfileService;
    private final PublicUserProfileService publicUserProfileService;
    private final CommunityService communityService;

    @GetMapping("/me")
    public ResponseEntity<UserInfoResponseDTO> getUserInfo() {
        return ResponseEntity.ok().body(this.userProfileService.getMyProfile());
    }

    @GetMapping("/by-username/{username}")
    public ResponseEntity<PublicUserProfileResponseDTO> getPublicUserProfile(@PathVariable String username) {
        return ResponseEntity.ok(publicUserProfileService.getByUsername(username));
    }

    /*
     * Get all communities owned by current user
     */
    @GetMapping("/me/communities/owned")
    public ResponseEntity<PageResponseDTO<CommunityPreviewResponseDTO>> getAllCommunitiesOfOwner(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(
                communityService.getAllCommunitiesOfOwner(pageable));
    }

    /*
     * Get all communities joined by current user
     */
    @GetMapping("/me/communities/joined")
    public ResponseEntity<PageResponseDTO<CommunityPreviewResponseDTO>> getAllCommunitiesOfJoin(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(
                communityService.getAllCommunitiesOfJoin(pageable));
    }
}
