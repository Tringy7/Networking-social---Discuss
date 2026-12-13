package com.discuss.discuss.service.auth;

import com.discuss.discuss.dto.auth.*;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.auth.*;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.service.auth.TokenService;
import com.discuss.discuss.service.auth.social.*;
import com.discuss.discuss.service.user.UserProfileService;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class SocialAuthServiceTest {
    private final SocialAuthProviderFactory factory = mock(SocialAuthProviderFactory.class);
    private final SocialAuthProvider provider = mock(SocialAuthProvider.class);
    private final UserRepository users = mock(UserRepository.class);
    private final UserProfileService profiles = mock(UserProfileService.class);
    private final TokenService tokens = mock(TokenService.class);
    private final SocialAuthService service = new SocialAuthService(factory, users, profiles, tokens);

    @Test
    void loginWithProviderCreatesActiveGoogleAccountWithNormalizedEmail() {
        providerContext(true);
        when(users.save(any())).thenAnswer(c -> c.getArgument(0));
        service.loginWithProvider("google", "provider-token");
        verify(users).save(argThat(u -> u.getEmail().equals("alice@example.test") && u.getUsername().equals("alice")
                && u.getProvider() == Provider.GOOGLE && u.getStatus() == UserStatus.ACTIVE && u.getPassword() == null));
        verify(profiles).upsertDisplayName(any(User.class), eq("Alice"));
        verify(tokens).issueTokens(any(User.class));
    }

    @Test
    void loginWithProviderReusesExistingActiveAccount() {
        providerContext(true);
        var user = User.builder().id(1L).username("alice").status(UserStatus.ACTIVE).provider(Provider.GOOGLE).build();
        when(users.findByEmail("alice@example.test")).thenReturn(Optional.of(user));
        var result = new AuthResult(user, "access", "refresh");
        when(tokens.issueTokens(user)).thenReturn(result);
        assertThat(service.loginWithProvider("google", "provider-token")).isSameAs(result);
        verify(users, never()).save(any());
    }

    @Test
    void loginWithProviderRejectsUnverifiedProviderEmail() {
        providerContext(false);
        assertThatExceptionOfType(AuthException.class).isThrownBy(() -> service.loginWithProvider("google", "provider-token"))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.UNSUPPORTED_PROVIDER);
        verifyNoInteractions(users, profiles, tokens);
    }

    @Test
    void handleUserHasStatusPendingActivatesGoogleAccountAndRemovesLocalPassword() {
        var user = User.builder().status(UserStatus.PENDING).provider(Provider.LOCAL).password("hash").build();
        assertThat(service.handleUserHasStatusPending(user, "Alice")).isSameAs(user);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getProvider()).isEqualTo(Provider.GOOGLE);
        assertThat(user.getPassword()).isNull();
        verify(users).save(user);
        verify(profiles).upsertDisplayName(user, "Alice");
    }

    private void providerContext(boolean verified) {
        when(factory.getProvider("google")).thenReturn(provider);
        when(provider.verifyToken("provider-token")).thenReturn(SocialUserInfo.builder()
                .email(" ALICE@EXAMPLE.TEST ").name("Alice").emailVerified(verified).build());
    }
}
