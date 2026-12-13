package com.discuss.discuss.dto.user;

import com.discuss.discuss.enums.Gender;
import com.discuss.discuss.enums.Provider;
import com.discuss.discuss.enums.UserRole;
import com.discuss.discuss.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponseDTO {

    private Long id;
    private String username;
    private String email;
    private String googleEmail;
    private Provider provider;
    private UserRole role;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Profile profile;

    private PrivacySettings privacySettings;
    private UserReputationDTO reputation;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Profile {
        private String displayName;
        private String bio;
        private String avatar;
        private String banner;
        private LocalDate dateOfBirth;
        private Gender gender;
        private String location;
        private String website;
        private String occupation;
        private String interests;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrivacySettings {
        private boolean showDateOfBirth;
        private boolean showLocation;
        private boolean showBio;
        private boolean showEmail;
        private boolean showGender;
        private boolean showWebsite;
        private boolean showOccupation;
        private boolean showInterests;
        private boolean showCommunities;
    }
}
