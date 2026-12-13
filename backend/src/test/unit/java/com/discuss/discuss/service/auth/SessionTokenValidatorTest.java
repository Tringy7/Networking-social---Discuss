package com.discuss.discuss.service.auth;

import com.discuss.discuss.entity.AuthSession;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.repository.AuthSessionRepository;
import com.discuss.discuss.service.auth.SessionTokenValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SessionTokenValidatorTest {
    private final AuthSessionRepository sessions = mock(AuthSessionRepository.class);
    private final SessionTokenValidator validator = new SessionTokenValidator(sessions);
    private final User user = User.builder().username("alice").status(UserStatus.ACTIVE).build();
    private final AuthSession session = AuthSession.builder().id("session-1").user(user)
            .expiresAt(Instant.now().plusSeconds(3600)).revoked(false).build();

    @Test
    void validateAcceptsActiveUnexpiredSessionForTokenSubject() {
        existingSession();
        assertThat(validator.validate(token("session-1", "alice")).hasErrors()).isFalse();
    }

    @Test
    void validateRejectsMissingSessionClaimWithoutDatabaseLookup() {
        var jwt = Jwt.withTokenValue("test").header("alg", "HS256").subject("alice").build();
        assertInvalid(jwt);
        verifyNoInteractions(sessions);
    }

    @Test
    void validateRejectsNonStringSessionClaimWithoutDatabaseLookup() {
        assertInvalid(token(42L, "alice"));
        verifyNoInteractions(sessions);
    }

    @Test
    void validateRejectsUnknownSession() {
        assertInvalid(token("missing", "alice"));
    }

    @Test
    void validateRejectsRevokedSession() {
        existingSession();
        session.setRevoked(true);
        assertInvalid(token("session-1", "alice"));
    }

    @Test
    void validateRejectsExpiredSession() {
        existingSession();
        session.setExpiresAt(Instant.now().minusSeconds(3600));
        assertInvalid(token("session-1", "alice"));
    }

    @Test
    void validateRejectsSessionOwnedByAnotherTokenSubject() {
        existingSession();
        assertInvalid(token("session-1", "mallory"));
    }

    @ParameterizedTest
    @EnumSource(value = UserStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "ACTIVE")
    void validateRejectsInactiveSessionOwner(UserStatus status) {
        existingSession();
        user.setStatus(status);
        assertInvalid(token("session-1", "alice"));
    }

    private void existingSession() {
        when(sessions.findById("session-1")).thenReturn(Optional.of(session));
    }

    private Jwt token(Object sessionId, String subject) {
        return Jwt.withTokenValue("test").header("alg", "HS256").subject(subject).claim("sid", sessionId).build();
    }

    private void assertInvalid(Jwt token) {
        assertThat(validator.validate(token).getErrors()).singleElement()
                .satisfies(error -> assertThat(error.getErrorCode()).isEqualTo("invalid_token"));
    }
}
