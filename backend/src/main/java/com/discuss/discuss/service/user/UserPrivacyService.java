package com.discuss.discuss.service.user;

import com.discuss.discuss.dto.user.UserInfoResponseDTO;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.UserPrivacySettings;
import com.discuss.discuss.repository.UserPrivacySettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserPrivacyService {

    private final UserPrivacySettingsRepository privacyRepository;

    private final UserService userService;

    @Transactional
    public UserInfoResponseDTO.PrivacySettings updateMyPrivacy(
            Boolean showDateOfBirth,
            Boolean showLocation,
            Boolean showBio,
            Boolean showEmail,
            Boolean showGender,
            Boolean showWebsite,
            Boolean showOccupation,
            Boolean showInterests,
            Boolean showCommunities) {
        User user = userService.getCurrentUser();
        UserPrivacySettings settings = privacyRepository.findByUser(user)
                .orElseGet(() -> UserPrivacySettings.builder()
                        .user(user)
                        .showDateOfBirth(false)
                        .showLocation(false)
                        .build());

        if (showDateOfBirth != null) {
            settings.setShowDateOfBirth(showDateOfBirth);
        }
        if (showLocation != null) {
            settings.setShowLocation(showLocation);
        }
        if (showBio != null)
            settings.setShowBio(showBio);
        if (showEmail != null)
            settings.setShowEmail(showEmail);
        if (showGender != null)
            settings.setShowGender(showGender);
        if (showWebsite != null)
            settings.setShowWebsite(showWebsite);
        if (showOccupation != null)
            settings.setShowOccupation(showOccupation);
        if (showInterests != null)
            settings.setShowInterests(showInterests);
        if (showCommunities != null)
            settings.setShowCommunities(showCommunities);
        if (showDateOfBirth != null || showLocation != null || showBio != null || showEmail != null
                || showGender != null || showWebsite != null || showOccupation != null
                || showInterests != null || showCommunities != null) {
            privacyRepository.save(settings);
        }

        return new UserInfoResponseDTO.PrivacySettings(
                settings.isShowDateOfBirth(), settings.isShowLocation(), settings.isShowBio(),
                settings.isShowEmail(), settings.isShowGender(), settings.isShowWebsite(),
                settings.isShowOccupation(), settings.isShowInterests(), settings.isShowCommunities());
    }

    public UserInfoResponseDTO.PrivacySettings updateMyPrivacy(Boolean showDateOfBirth, Boolean showLocation) {
        return updateMyPrivacy(showDateOfBirth, showLocation, null, null, null, null, null, null, null);
    }

    @Transactional
    public void createDefaultPrivacy(User user) {
        privacyRepository.save(UserPrivacySettings.builder()
                .user(user)
                .build());
    }
}
