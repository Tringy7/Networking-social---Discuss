package com.discuss.discuss.dto.user;

import com.discuss.discuss.enums.Gender;
import com.discuss.discuss.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicUserProfileResponseDTO {

    private Long userId;
    private String username;
    private LocalDateTime joinedAt;
    private String email;
    private UserRole role;

    private Profile profile;
    private UserReputationDTO reputation;
    private List<CommunitySummary> communities;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommunitySummary {
        private String name;
        private long memberCount;
        private String role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Profile {
        private String displayName;
        private String bio;
        private String avatar;
        private String banner;
        private String dateOfBirth;
        private Gender gender;
        private String location;
        private String website;
        private String occupation;
        private String interests;
    }
}
