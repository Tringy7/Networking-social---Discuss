package com.discuss.discuss.service.user;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.mapper.user.UserMapper;
import com.discuss.discuss.repository.*;
import com.discuss.discuss.service.user.*;
import com.discuss.discuss.service.media.MinioService;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PublicUserProfileServiceTest {
    private final UserService users = mock(UserService.class);
    private final UserProfileRepository profiles = mock(UserProfileRepository.class);
    private final UserPrivacySettingsRepository privacy = mock(UserPrivacySettingsRepository.class);
    private final CommunityMemberRepository communityMembers = mock(CommunityMemberRepository.class);
    private final UserReputationService reputation = mock(UserReputationService.class);
    private final PublicUserProfileService service = new PublicUserProfileService(users, profiles, privacy, communityMembers,
            new UserMapper(mock(MinioService.class)), reputation);
    private final User user = User.builder().id(1L).username("alice").build();
    private final UserProfile profile = UserProfile.builder().dateOfBirth(LocalDate.of(2000, 2, 3)).location("Saigon").build();

    @Test
    void getByIdHidesPersonalFieldsWhenPrivacySettingsAreMissing() {
        when(users.getById(1L)).thenReturn(user);
        when(profiles.findByUser(user)).thenReturn(Optional.of(profile));
        var result = service.getById(1L);
        assertThat(result.getProfile().getDateOfBirth()).isNull();
        assertThat(result.getProfile().getLocation()).isNull();
    }

    @Test
    void getByUsernameShowsOnlyExplicitlyEnabledPersonalFields() {
        when(users.getByUsername("alice")).thenReturn(user);
        when(profiles.findByUser(user)).thenReturn(Optional.of(profile));
        when(privacy.findByUser(user)).thenReturn(Optional.of(UserPrivacySettings.builder()
                .showDateOfBirth(true).showLocation(false).build()));
        var result = service.getByUsername("alice");
        assertThat(result.getProfile().getDateOfBirth()).isEqualTo("03/02/2000");
        assertThat(result.getProfile().getLocation()).isNull();
    }

    @Test
    void getByUsernameHandlesMissingProfileWithoutInventingFields() {
        when(users.getByUsername("alice")).thenReturn(user);
        var result = service.getByUsername("alice");
        assertThat(result.getUsername()).isEqualTo("alice");
        assertThat(result.getProfile()).isNull();
    }
}
