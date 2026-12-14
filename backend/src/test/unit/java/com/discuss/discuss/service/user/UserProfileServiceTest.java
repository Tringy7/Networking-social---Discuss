package com.discuss.discuss.service.user;

import com.discuss.discuss.dto.user.UpdateProfileRequestDTO;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.mapper.user.*;
import com.discuss.discuss.repository.*;
import com.discuss.discuss.service.media.MinioService;
import com.discuss.discuss.service.user.*;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserProfileServiceTest {
    private final UserProfileRepository profiles = mock(UserProfileRepository.class);
    private final UserPrivacySettingsRepository privacy = mock(UserPrivacySettingsRepository.class);
    private final UserService users = mock(UserService.class);
    private final UserReputationService reputation = mock(UserReputationService.class);
    private final UserProfileService service = new UserProfileService(profiles, privacy, users,
            Mappers.getMapper(UserUpdateMapper.class), new UserMapper(mock(MinioService.class)), reputation);
    private final User user = User.builder().id(1L).username("alice").email("alice@example.test").build();

    @Test
    void createProfileAssociatesDisplayNameWithGivenUser() {
        service.createProfile(user, "Alice");
        verify(profiles).save(argThat(p -> p.getUser() == user && p.getDisplayName().equals("Alice")));
    }

    @Test
    void createProfileIfAbsentCreatesMissingProfile() {
        service.createProfileIfAbsent(user, "Alice");
        verify(profiles).save(argThat(p -> p.getUser() == user && p.getDisplayName().equals("Alice")));
    }

    @Test
    void createProfileIfAbsentPreservesExistingDisplayName() {
        var profile = UserProfile.builder().user(user).displayName("Existing").build();
        when(profiles.findByUser(user)).thenReturn(Optional.of(profile));
        service.createProfileIfAbsent(user, "Replacement");
        assertThat(profile.getDisplayName()).isEqualTo("Existing");
        verify(profiles, never()).save(any());
    }

    @Test
    void upsertDisplayNameUpdatesExistingProfile() {
        var profile = UserProfile.builder().user(user).displayName("Old").build();
        when(profiles.findByUser(user)).thenReturn(Optional.of(profile));
        service.upsertDisplayName(user, "New");
        assertThat(profile.getDisplayName()).isEqualTo("New");
        verify(profiles).save(profile);
    }

    @Test
    void upsertDisplayNameCreatesMissingProfile() {
        service.upsertDisplayName(user, "New");
        verify(profiles).save(argThat(p -> p.getUser() == user && p.getDisplayName().equals("New")));
    }

    @Test
    void getMyProfileBuildsCurrentAccountResponseWhenOptionalRowsAreMissing() {
        when(users.getCurrentUser()).thenReturn(user);
        var result = service.getMyProfile();
        assertThat(result.getUsername()).isEqualTo("alice");
        assertThat(result.getEmail()).isEqualTo("alice@example.test");
        assertThat(result.getProfile()).isNull();
        assertThat(result.getPrivacySettings()).isNull();
        verify(reputation).getReputation(1L);
    }

    @Test
    void updateMyProfileAppliesProvidedFieldsAndPreservesOmittedFields() {
        when(users.getCurrentUser()).thenReturn(user);
        var profile = UserProfile.builder().user(user).displayName("Old").bio("Keep bio").location("Old city").build();
        var settings = UserPrivacySettings.builder().user(user).showLocation(true).showDateOfBirth(true).build();
        when(profiles.findByUser(user)).thenReturn(Optional.of(profile));
        when(privacy.findByUser(user)).thenReturn(Optional.of(settings));
        var request = new UpdateProfileRequestDTO(" Alice ", null, null, null, " Saigon ", null, null, null, null, false);
        var result = service.updateMyProfile(request);
        assertThat(profile.getDisplayName()).isEqualTo("Alice");
        assertThat(profile.getBio()).isEqualTo("Keep bio");
        assertThat(profile.getLocation()).isEqualTo("Saigon");
        assertThat(settings.isShowLocation()).isFalse();
        assertThat(settings.isShowDateOfBirth()).isTrue();
        assertThat(result.getProfile().getDisplayName()).isEqualTo("Alice");
        verify(profiles).save(profile);
        verify(privacy).save(settings);
    }

    @Test
    void updateMyProfileCreatesMissingProfileAndPrivacyForCurrentUser() {
        when(users.getCurrentUser()).thenReturn(user);
        service.updateMyProfile(new UpdateProfileRequestDTO("Alice", "", null, null, null, null, null, null, false, true));
        verify(profiles).save(argThat(p -> p.getUser() == user && p.getDisplayName().equals("Alice") && p.getBio().isEmpty()));
        verify(privacy).save(argThat(p -> p.getUser() == user && !p.isShowDateOfBirth() && p.isShowLocation()));
    }
}
