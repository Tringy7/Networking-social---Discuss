package com.discuss.discuss.service.auth;

import com.discuss.discuss.enums.OtpPurpose;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.service.auth.email.OtpService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.Duration;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {
    @Mock RedisTemplate<String, String> redis;
    @Mock ValueOperations<String, String> values;
    OtpService service;
    final String email = "otp@example.test";
    final String key = OtpPurpose.VERIFY_EMAIL.getPrefix() + email;
    final String attempts = "otp:attempts:VERIFY_EMAIL:" + email;

    @BeforeEach void setUp() {
        service = new OtpService(redis);
        ReflectionTestUtils.setField(service, "expirationMinutes", 10L);
        ReflectionTestUtils.setField(service, "resendCooldownSeconds", 60L);
    }
    @Test void shouldGenerateSixDigitsWithExpiryAndResetAttempts() {
        when(redis.opsForValue()).thenReturn(values);
        String code = service.generateOtp(OtpPurpose.VERIFY_EMAIL, email);
        assertThat(code).matches("[1-9][0-9]{5}");
        verify(values).set(key, code, Duration.ofMinutes(10));
        verify(values).set("otp:cooldown:VERIFY_EMAIL:" + email, "1", Duration.ofSeconds(60));
        verify(redis).delete(attempts);
    }
    @Test void shouldConsumeMatchingCodeAtFifthAttempt() {
        when(redis.opsForValue()).thenReturn(values);
        when(values.increment(attempts)).thenReturn(5L);
        when(values.get(key)).thenReturn("123456");
        assertThat(service.verifyOtp(OtpPurpose.VERIFY_EMAIL, email, "123456")).isTrue();
        verify(redis).delete(key);
        verify(redis).delete(attempts);
    }
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {"000000", "12345", "1234567"})
    void shouldRejectInvalidCodeWithoutConsumingStoredOtp(String code) {
        when(redis.opsForValue()).thenReturn(values);
        when(values.increment(attempts)).thenReturn(1L);
        when(values.get(key)).thenReturn("123456");
        assertThat(service.verifyOtp(OtpPurpose.VERIFY_EMAIL, email, code)).isFalse();
        verify(redis).expire(attempts, Duration.ofMinutes(10));
        verify(redis, never()).delete(key);
    }
    @Test void shouldRejectSixthAttemptEvenWhenCodeMatches() {
        when(redis.opsForValue()).thenReturn(values);
        when(values.increment(attempts)).thenReturn(6L);
        assertThatThrownBy(() -> service.verifyOtp(OtpPurpose.VERIFY_EMAIL, email, "123456"))
                .isInstanceOf(AuthException.class);
        verify(redis).delete(key);
        verify(values, never()).get(key);
    }

    @ParameterizedTest
    @CsvSource({"true,true", "false,false", ",false"})
    void isInCooldownRequiresExistingPurposeSpecificCooldownKey(Boolean exists, boolean expected) {
        when(redis.hasKey("otp:cooldown:VERIFY_EMAIL:" + email)).thenReturn(exists);
        assertThat(service.isInCooldown(OtpPurpose.VERIFY_EMAIL, email)).isEqualTo(expected);
        verify(redis, never()).hasKey("otp:cooldown:FORGOT_PASSWORD:" + email);
    }

    @Test
    void getCooldownSecondsReturnsConfiguredResendDelay() {
        assertThat(service.getCooldownSeconds()).isEqualTo(60L);
        verifyNoInteractions(redis);
    }
}
