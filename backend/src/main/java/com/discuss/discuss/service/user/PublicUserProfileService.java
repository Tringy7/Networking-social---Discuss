package com.discuss.discuss.service.user;

import com.discuss.discuss.dto.user.PublicUserProfileResponseDTO;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.UserPrivacySettings;
import com.discuss.discuss.entity.UserProfile;
import com.discuss.discuss.enums.CommunityStatus;
import com.discuss.discuss.enums.CommunityVisibility;
import com.discuss.discuss.enums.MembershipStatus;
import com.discuss.discuss.mapper.user.UserMapper;
import com.discuss.discuss.repository.CommunityMemberRepository;
import com.discuss.discuss.repository.UserPrivacySettingsRepository;
import com.discuss.discuss.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PublicUserProfileService {

    private static final DateTimeFormatter DOB_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final UserService userService;
    private final UserProfileRepository profileRepository;
    private final UserPrivacySettingsRepository privacyRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final UserMapper userMapper;
    private final UserReputationService reputation;

    @Transactional(readOnly = true)
    public PublicUserProfileResponseDTO getById(Long userId) {
        return buildPublicProfile(userService.getById(userId));
    }

    @Transactional(readOnly = true)
    public PublicUserProfileResponseDTO getByUsername(String username) {
        return buildPublicProfile(userService.getByUsername(username));
    }

    private PublicUserProfileResponseDTO buildPublicProfile(User user) {
        UserProfile profile = profileRepository.findByUser(user).orElse(null);
        UserPrivacySettings privacy = privacyRepository.findByUser(user).orElse(null);

        User viewer = userService.getCurrentUserOrNull();
        boolean isOwnProfile = viewer != null && viewer.getId().equals(user.getId());
        PublicUserProfileResponseDTO response = userMapper.toPublicUserProfileResponse(
                user,
                profile,
                privacy != null && privacy.isShowEmail() ? user.getEmail() : null,
                profile != null && (privacy == null || privacy.isShowBio()) ? profile.getBio() : null,
                resolveVisibleDateOfBirth(profile, privacy),
                profile != null && (privacy == null || privacy.isShowGender()) ? profile.getGender() : null,
                resolveVisibleLocation(profile, privacy),
                profile != null && (privacy == null || privacy.isShowWebsite()) ? profile.getWebsite() : null,
                profile != null && (privacy == null || privacy.isShowOccupation()) ? profile.getOccupation() : null,
                profile != null && (privacy == null || privacy.isShowInterests()) ? profile.getInterests() : null,
                reputation.getReputation(user.getId())
        );
        if (isOwnProfile || (privacy != null && privacy.isShowCommunities())) {
            response.setCommunities(communityMemberRepository.findPublicProfileCommunities(
                            user.getId(), MembershipStatus.ACTIVE, CommunityStatus.ACTIVE,
                            CommunityVisibility.PUBLIC, PageRequest.of(0, 12))
                    .stream()
                    .map(community -> new PublicUserProfileResponseDTO.CommunitySummary(
                            community.getName(), community.getMemberCount(), community.getRole().name()))
                    .toList());
        }
        return response;
    }

    private String resolveVisibleDateOfBirth(UserProfile profile, UserPrivacySettings privacy) {
        if (profile == null || privacy == null) {
            return null;
        }
        LocalDate dateOfBirth = profile.getDateOfBirth();
        return privacy.isShowDateOfBirth() && dateOfBirth != null
                ? dateOfBirth.format(DOB_FORMAT)
                : null;
    }

    private String resolveVisibleLocation(UserProfile profile, UserPrivacySettings privacy) {
        if (profile == null || privacy == null) {
            return null;
        }
        return privacy.isShowLocation() ? profile.getLocation() : null;
    }
}
