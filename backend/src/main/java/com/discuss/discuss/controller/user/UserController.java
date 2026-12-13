package com.discuss.discuss.controller.user;

import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.community.CommunityPreviewResponseDTO;
import com.discuss.discuss.dto.user.PublicUserProfileResponseDTO;
import com.discuss.discuss.dto.user.UpdateProfileRequestDTO;
import com.discuss.discuss.dto.user.UserInfoResponseDTO;
import com.discuss.discuss.service.community.CommunityService;
import com.discuss.discuss.service.media.ImageService;
import com.discuss.discuss.service.user.PublicUserProfileService;
import com.discuss.discuss.service.user.UserPrivacyService;
import com.discuss.discuss.service.user.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserProfileService userProfileService;
    private final UserPrivacyService userPrivacyService;
    private final PublicUserProfileService publicUserProfileService;

    private final ImageService imageService;
    private final CommunityService communityService;

    @GetMapping({"/users/me", "/user/me"})
    public ResponseEntity<UserInfoResponseDTO> getUserInfo() {
        return ResponseEntity.ok().body(this.userProfileService.getMyProfile());
    }

    @PutMapping(value = {"/users/me/avatar", "/user/me/avatar"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserInfoResponseDTO> setAvatar(
            @RequestParam("file") MultipartFile file) {
        imageService.setAvatarForUser(file);
        return ResponseEntity.ok().body(this.userProfileService.getMyProfile());
    }

    // New banner, edit banner
    @PutMapping(value = {"/users/me/banner", "/user/me/banner"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserInfoResponseDTO> setBanner(
            @RequestParam("file") MultipartFile file) {
        imageService.setBannerForUser(file);
        return ResponseEntity.ok().body(this.userProfileService.getMyProfile());
    }

    @GetMapping({"/users/by-username/{username}", "/user/{username}"})
    public ResponseEntity<PublicUserProfileResponseDTO> getPublicUserProfile(@PathVariable String username) {
        return ResponseEntity.ok(publicUserProfileService.getByUsername(username));
    }

    /*
     * Get all communities owned by current user
     */
    @GetMapping({"/users/me/communities/owned", "/user/me/owned"})
    public ResponseEntity<PageResponseDTO<CommunityPreviewResponseDTO>> getAllCommunitiesOfOwner(
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(
                communityService.getAllCommunitiesOfOwner(pageable)
        );
    }

    /*
     * Get all communities joined by current user
     */
    @GetMapping({"/users/me/communities/joined", "/user/me/joined"})
    public ResponseEntity<PageResponseDTO<CommunityPreviewResponseDTO>> getAllCommunitiesOfJoin(
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(
                communityService.getAllCommunitiesOfJoin(pageable)
        );
    }


    public record UpdatePrivacyRequest(
            Boolean showDateOfBirth,
            Boolean showLocation,
            Boolean showBio,
            Boolean showEmail,
            Boolean showGender,
            Boolean showWebsite,
            Boolean showOccupation,
            Boolean showInterests,
            Boolean showCommunities
    ) {}

    @PatchMapping("/users/me/settings/privacy")
    public UserInfoResponseDTO.PrivacySettings updatePrivacy(@RequestBody UpdatePrivacyRequest request) {
        return userPrivacyService.updateMyPrivacy(
                request.showDateOfBirth(), request.showLocation(), request.showBio(), request.showEmail(),
                request.showGender(), request.showWebsite(), request.showOccupation(),
                request.showInterests(), request.showCommunities());
    }

    @PatchMapping({"/users/me/profile", "/user/me/profile"})
    public ResponseEntity<UserInfoResponseDTO> editUserInfo(
            @Valid @RequestBody UpdateProfileRequestDTO request
    ) {
        return ResponseEntity.ok(userProfileService.updateMyProfile(request));
    }
}
