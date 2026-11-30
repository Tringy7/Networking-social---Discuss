package com.discuss.discuss.service.auth;

import com.discuss.discuss.enums.OtpPurpose;
import com.discuss.discuss.exception.auth.AuthErrorCode;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.service.auth.email.PasswordResetTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetTokenServiceTest {
    @Mock RedisTemplate<String, String> redis;
    @Mock ValueOperations<String, String> values;
    private PasswordResetTokenService service;

    @BeforeEach
    void setUp() {
        service = new PasswordResetTokenService(redis);
        ReflectionTestUtils.setField(service, "expirationMinutes", 10L);
    }

    @Test
    void generateTokenReturnsUrlSafeSecretAndStoresOnlyItsHashWithExpiry() throws Exception {
        when(redis.opsForValue()).thenReturn(values);
        String token = service.generateToken("alice@example.test");
        assertThat(token).matches("[A-Za-z0-9_-]{43}");
        assertThat(Base64.getUrlDecoder().decode(token)).hasSize(32);
        verify(values).set(key(token), "alice@example.test", Duration.ofMinutes(10));
        verify(values, never()).set(eq(token), anyString(), any(Duration.class));
    }

    @Test
    void getEmailByTokenResolvesTheStoredHashWithoutConsumingIt() throws Exception {
        when(redis.opsForValue()).thenReturn(values);
        when(values.get(key("raw-token"))).thenReturn("alice@example.test");
        assertThat(service.getEmailByToken("raw-token")).isEqualTo("alice@example.test");
        verify(redis, never()).delete(anyString());
    }

    @Test
    void getEmailByTokenRejectsMissingOrExpiredToken() {
        when(redis.opsForValue()).thenReturn(values);
        assertInvalid(() -> service.getEmailByToken("expired"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void getEmailByTokenRejectsBlankTokenBeforeRedisAccess(String token) {
        assertInvalid(() -> service.getEmailByToken(token));
        verifyNoInteractions(redis);
    }

    @Test
    void consumeTokenDeletesTheHashedKey() throws Exception {
        when(redis.delete(key("raw-token"))).thenReturn(true);
        assertThatCode(() -> service.consumeToken("raw-token")).doesNotThrowAnyException();
        verify(redis).delete(key("raw-token"));
    }

    @Test
    void consumeTokenRejectsReplayAfterSuccessfulDeletion() throws Exception {
        when(redis.delete(key("raw-token"))).thenReturn(true, false);
        service.consumeToken("raw-token");
        assertInvalid(() -> service.consumeToken("raw-token"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void consumeTokenRejectsBlankTokenBeforeRedisAccess(String token) {
        assertInvalid(() -> service.consumeToken(token));
        verifyNoInteractions(redis);
    }

    private String key(String token) throws Exception {
        var hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
        return OtpPurpose.FORGOT_PASSWORD.getPrefix() + Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
    }

    private void assertInvalid(org.assertj.core.api.ThrowableAssert.ThrowingCallable action) {
        assertThatExceptionOfType(AuthException.class).isThrownBy(action)
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.INVALID_RESET_TOKEN);
    }
}
