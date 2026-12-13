package com.discuss.discuss.service.notification;

import com.discuss.discuss.entity.Community;
import com.discuss.discuss.entity.CommunityNotificationPreference;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.exception.community.CommunityErrorCode;
import com.discuss.discuss.exception.community.CommunityException;
import com.discuss.discuss.repository.CommunityNotificationPreferenceRepository;
import com.discuss.discuss.service.community.CommunityAuthorizationService;
import com.discuss.discuss.service.community.CommunitySupport;
import com.discuss.discuss.service.notification.CommunityNotificationPreferenceService;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommunityNotificationPreferenceServiceTest {
    private final UserService users = mock(UserService.class);
    private final CommunitySupport communities = mock(CommunitySupport.class);
    private final CommunityAuthorizationService authorization = mock(CommunityAuthorizationService.class);
    private final CommunityNotificationPreferenceRepository preferences = mock(CommunityNotificationPreferenceRepository.class);
    private final CommunityNotificationPreferenceService service =
            new CommunityNotificationPreferenceService(users, communities, authorization, preferences);
    private final User user = User.builder().id(1L).build();
    private final Community community = Community.builder().id(2L).build();

    @BeforeEach
    void setUp() {
        when(users.getCurrentUser()).thenReturn(user);
        when(communities.getCommunityByNameAndStatusActive("java")).thenReturn(community);
    }

    @Test
    void isNewPostNotificationEnabledDefaultsToTrueForAnActiveMember() {
        assertThat(service.isNewPostNotificationEnabled("java")).isTrue();
        verify(authorization).requireMembership(community, user);
        verify(preferences).findById(new CommunityNotificationPreference.Key(1L, 2L));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void isNewPostNotificationEnabledReturnsTheStoredPreference(boolean enabled) {
        var preference = mock(CommunityNotificationPreference.class);
        when(preference.isNewPostEnabled()).thenReturn(enabled);
        when(preferences.findById(new CommunityNotificationPreference.Key(1L, 2L)))
                .thenReturn(Optional.of(preference));
        assertThat(service.isNewPostNotificationEnabled("java")).isEqualTo(enabled);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void updateNewPostNotificationPreferenceWritesTheCurrentUserCommunityPair(boolean enabled) {
        service.updateNewPostNotificationPreference("java", enabled);
        verify(authorization).requireMembership(community, user);
        verify(preferences).savePreference(eq(1L), eq(2L), eq(enabled), any(LocalDateTime.class));
    }

    @Test
    void updateNewPostNotificationPreferenceRejectsNonmemberBeforeWriting() {
        doThrow(new CommunityException(CommunityErrorCode.ACTIVE_MEMBERSHIP_REQUIRED))
                .when(authorization).requireMembership(community, user);
        assertThatExceptionOfType(CommunityException.class)
                .isThrownBy(() -> service.updateNewPostNotificationPreference("java", false))
                .extracting(CommunityException::getError).isEqualTo(CommunityErrorCode.ACTIVE_MEMBERSHIP_REQUIRED);
        verifyNoInteractions(preferences);
    }
}
