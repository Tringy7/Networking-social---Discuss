package com.discuss.discuss.controller.user;

import com.discuss.discuss.dto.user.UpdateProfileRequestDTO;
import com.discuss.discuss.dto.user.UserInfoResponseDTO;
import com.discuss.discuss.service.media.ImageService;
import com.discuss.discuss.service.user.UserPrivacyService;
import com.discuss.discuss.service.user.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserSettingController {
    private final UserProfileService userProfileService;
    private final UserPrivacyService userPrivacyService;
    private final ImageService imageService;

    @PutMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserInfoResponseDTO> setAvatar(
            @RequestParam("file") MultipartFile file) {
        imageService.setAvatarForUser(file);
        return ResponseEntity.ok().body(this.userProfileService.getMyProfile());
    }

    @PutMapping(value = "/banner", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserInfoResponseDTO> setBanner(
            @RequestParam("file") MultipartFile file) {
        imageService.setBannerForUser(file);
        return ResponseEntity.ok().body(this.userProfileService.getMyProfile());
    }

    @PatchMapping("/profile")
    public ResponseEntity<UserInfoResponseDTO> editUserInfo(
            @Valid @RequestBody UpdateProfileRequestDTO request) {
        return ResponseEntity.ok(userProfileService.updateMyProfile(request));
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
            Boolean showCommunities) {
    }

    @PatchMapping("/settings/privacy")
    public UserInfoResponseDTO.PrivacySettings updatePrivacy(@RequestBody UpdatePrivacyRequest request) {
        return userPrivacyService.updateMyPrivacy(
                request.showDateOfBirth(), request.showLocation(), request.showBio(), request.showEmail(),
                request.showGender(), request.showWebsite(), request.showOccupation(),
                request.showInterests(), request.showCommunities());
    }
}
