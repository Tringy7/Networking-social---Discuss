package com.discuss.discuss.service.auth;

import com.discuss.discuss.service.auth.*;

import com.discuss.discuss.entity.AuthSession;
import com.discuss.discuss.entity.RefreshToken;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.exception.auth.AuthErrorCode;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.repository.AuthSessionRepository;
import com.discuss.discuss.repository.RefreshTokenRepository;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.exception.auth.RefreshTokenReusedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    @Mock JwtService jwtService;
    @Mock AuthSessionRepository sessions;
    @Mock RefreshTokenRepository refreshTokens;
    @Mock UserRepository users;

    @InjectMocks TokenService tokens;

    @AfterEach
    void clearContext() { SecurityContextHolder.clearContext(); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void rejectsMissingRefreshTokenBeforeLookingUpSession(String rawToken) {
        assertThatExceptionOfType(AuthException.class)
                .isThrownBy(() -> tokens.refreshToken(rawToken))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.REFRESH_TOKEN_MISSING);
        verifyNoInteractions(jwtService, sessions, refreshTokens);
    }

    @Test
    void rejectsRevokedSessionBeforeLookingUpRefreshToken() {
        AuthSession session = activeSession();
        session.setRevoked(true);

        assertThatExceptionOfType(AuthException.class)
                .isThrownBy(() -> tokens.refreshToken("raw-token"))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.INVALID_REFRESH_TOKEN);
        verifyNoInteractions(refreshTokens);
    }

    @Test
    void rejectsExpiredStoredTokenWithoutRotatingIt() {
        AuthSession session = activeSession();
        RefreshToken token = RefreshToken.builder().session(session).user(session.getUser())
                .expiresAt(LocalDateTime.now().minusHours(1)).revoked(false).build();
        when(jwtService.hashToken("raw-token")).thenReturn("token-hash");
        when(refreshTokens.findByTokenForUpdate("token-hash")).thenReturn(Optional.of(token));

        assertThatExceptionOfType(AuthException.class)
                .isThrownBy(() -> tokens.refreshToken("raw-token"))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.REFRESH_TOKEN_EXPIRED);
        verify(refreshTokens, never()).save(any());
    }

    @Test
    void issueTokensCreatesDeviceSessionAndStoresHashedRefreshToken() {
        var user = User.builder().id(1L).username("tri").build();
        when(sessions.save(any())).thenAnswer(c -> c.getArgument(0));
        when(jwtService.getRefreshTokenExpiration()).thenReturn(Instant.now().plusSeconds(3600));
        when(jwtService.createAccessToken(eq("tri"), eq(user), anyString())).thenReturn("access");
        when(jwtService.createRefreshToken(eq("tri"), eq(user), anyString())).thenReturn("refresh");
        when(jwtService.hashToken("refresh")).thenReturn("hash");
        var result = tokens.issueTokens(user);
        assertThat(result.getAccessToken()).isEqualTo("access");
        assertThat(result.getRefreshToken()).isEqualTo("refresh");
        verify(sessions).save(argThat(s -> s.getUser() == user && s.getId() != null && !s.isRevoked()));
        verify(refreshTokens).save(argThat(t -> t.getToken().equals("hash") && !t.getRevoked() && t.getSession() != null));
    }

    @Test
    void refreshTokenRotatesOldTokenWithinItsExistingSession() {
        var session = activeSession();
        var previous = RefreshToken.builder().user(session.getUser()).session(session).revoked(false)
                .expiresAt(LocalDateTime.now().plusHours(1)).build();
        when(jwtService.hashToken("raw-token")).thenReturn("old-hash");
        when(refreshTokens.findByTokenForUpdate("old-hash")).thenReturn(Optional.of(previous));
        when(jwtService.getRefreshTokenExpiration()).thenReturn(Instant.now().plusSeconds(7200));
        when(jwtService.createAccessToken("tri", session.getUser(), "device-1")).thenReturn("new-access");
        when(jwtService.createRefreshToken("tri", session.getUser(), "device-1")).thenReturn("new-refresh");
        when(jwtService.hashToken("new-refresh")).thenReturn("new-hash");
        var result = tokens.refreshToken("raw-token");
        assertThat(previous.getRevoked()).isTrue();
        assertThat(result.getRefreshToken()).isEqualTo("new-refresh");
        verify(refreshTokens).save(argThat(t -> t.getSession() == session && t.getToken().equals("new-hash")));
        verify(sessions, never()).save(any());
    }

    @Test
    void refreshTokenReuseRevokesTheEntireCompromisedSession() {
        var session = activeSession();
        var previous = RefreshToken.builder().user(session.getUser()).session(session).revoked(true).build();
        when(jwtService.hashToken("raw-token")).thenReturn("hash");
        when(refreshTokens.findByTokenForUpdate("hash")).thenReturn(Optional.of(previous));
        assertThatExceptionOfType(RefreshTokenReusedException.class).isThrownBy(() -> tokens.refreshToken("raw-token"));
        assertThat(session.isRevoked()).isTrue();
        verify(refreshTokens).revokeBySessionId("device-1");
        verify(refreshTokens, never()).save(any());
    }

    @Test
    void revokeRefreshTokenRevokesCookieSessionAndAllItsTokens() {
        var session = AuthSession.builder().id("device-1").build();
        when(jwtService.hashToken("cookie")).thenReturn("hash");
        when(refreshTokens.findByToken("hash")).thenReturn(Optional.of(RefreshToken.builder().session(session).build()));
        when(sessions.findForUpdate("device-1")).thenReturn(Optional.of(session));
        tokens.revokeRefreshToken("cookie");
        assertThat(session.isRevoked()).isTrue();
        verify(refreshTokens).revokeBySessionId("device-1");
    }

    @Test
    void revokeAllUserTokensRevokesAllActiveDeviceAndRefreshTokens() {
        var user = User.builder().id(1L).build();
        var token = RefreshToken.builder().revoked(false).build();
        when(refreshTokens.findByUser_IdAndRevokedFalse(1L)).thenReturn(List.of(token));
        tokens.revokeAllUserTokens(user);
        assertThat(token.getRevoked()).isTrue();
        verify(sessions).revokeAllForUser(1L);
    }

    @Test
    void listSessionsMarksCurrentDeviceAndRestrictsToCurrentUser() {
        installJwt();
        var user = User.builder().id(1L).username("tri").build();
        var session = AuthSession.builder().id("device-1").deviceName("Chrome").build();
        when(users.findByUsername("tri")).thenReturn(Optional.of(user));
        when(sessions.findByUser_IdAndRevokedFalseAndExpiresAtAfterOrderByLastActiveAtDesc(eq(1L), any()))
                .thenReturn(List.of(session));
        assertThat(tokens.listSessions()).singleElement().satisfies(s -> {
            assertThat(s.id()).isEqualTo("device-1");
            assertThat(s.current()).isTrue();
        });
    }

    @Test
    void revokeSessionRevokesOwnedDeviceAndReportsWhetherItIsCurrent() {
        installJwt();
        var session = AuthSession.builder().id("device-1").user(User.builder().username("tri").build()).build();
        when(sessions.findForUpdate("device-1")).thenReturn(Optional.of(session));
        assertThat(tokens.revokeSession("device-1")).isTrue();
        assertThat(session.isRevoked()).isTrue();
        verify(refreshTokens).revokeBySessionId("device-1");
    }

    @Test
    void revokeSessionCannotRevokeAnotherUsersDevice() {
        installJwt();
        var session = AuthSession.builder().id("other").user(User.builder().username("bob").build()).build();
        when(sessions.findForUpdate("other")).thenReturn(Optional.of(session));
        assertThatExceptionOfType(AuthException.class).isThrownBy(() -> tokens.revokeSession("other"))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.SESSION_NOT_FOUND);
        assertThat(session.isRevoked()).isFalse();
        verifyNoInteractions(refreshTokens);
    }

    private void installJwt() {
        var jwt = Jwt.withTokenValue("access").header("alg", "HS256").subject("tri").claim("sid", "device-1").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    private AuthSession activeSession() {
        User user = User.builder().id(1L).username("tri").status(UserStatus.ACTIVE).build();
        AuthSession session = AuthSession.builder().id("device-1").user(user)
                .expiresAt(Instant.now().plusSeconds(3600)).build();
        Jwt decoded = Jwt.withTokenValue("raw-token").header("alg", "HS256")
                .subject(user.getUsername()).claim("sid", session.getId()).build();
        when(jwtService.verifyRefreshToken("raw-token")).thenReturn(decoded);
        when(sessions.findForUpdate(session.getId())).thenReturn(Optional.of(session));
        return session;
    }
}
