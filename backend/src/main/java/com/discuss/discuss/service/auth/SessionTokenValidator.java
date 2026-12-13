
package com.discuss.discuss.service.auth;

import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.repository.AuthSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class SessionTokenValidator implements OAuth2TokenValidator<Jwt> {

    private static final String SESSION_ID_CLAIM = "sid";
    private static final String INVALID_TOKEN_CODE = "invalid_token";
    private static final String INVALID_SESSION_MESSAGE = "Session is no longer active";

    private final AuthSessionRepository sessions;

    @Override
    @Transactional(readOnly = true)
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        Object sessionId = jwt.getClaims().get(SESSION_ID_CLAIM);

        if (!(sessionId instanceof String id)) {
            return invalidSession();
        }

        boolean isActive = sessions.findById(id)
                .filter(session -> !session.isRevoked())
                .filter(session -> session.getExpiresAt().isAfter(Instant.now()))
                .filter(session -> session.getUser().getStatus() == UserStatus.ACTIVE)
                .filter(session -> session.getUser().getUsername().equals(jwt.getSubject()))
                .isPresent();

        if (!isActive) {
            return invalidSession();
        }

        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult invalidSession() {
        OAuth2Error error = new OAuth2Error(
                INVALID_TOKEN_CODE,
                INVALID_SESSION_MESSAGE,
                null
        );

        return OAuth2TokenValidatorResult.failure(error);
    }
}
