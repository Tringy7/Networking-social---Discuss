package com.discuss.discuss.integration.redis;

import com.discuss.discuss.enums.OtpPurpose;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.service.auth.email.OtpService;
import org.junit.jupiter.api.*;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.testcontainers.containers.GenericContainer;
import static org.assertj.core.api.Assertions.*;

class OtpRedisIT {
    static GenericContainer<?> container;
    static LettuceConnectionFactory connection;
    static StringRedisTemplate redis;
    OtpService service;
    String email;
    @BeforeAll static void start() {
        container = new GenericContainer<>("redis:7.4-alpine").withExposedPorts(6379);
        container.start();
        connection = new LettuceConnectionFactory(container.getHost(), container.getMappedPort(6379));
        connection.afterPropertiesSet();
        redis = new StringRedisTemplate(connection);
    }
    @AfterAll static void stop() {
        if (connection != null) connection.destroy();
        if (container != null) container.stop();
    }
    @BeforeEach void setUp() {
        service = new OtpService(redis);
        ReflectionTestUtils.setField(service, "expirationMinutes", 10L);
        ReflectionTestUtils.setField(service, "resendCooldownSeconds", 60L);
        email = java.util.UUID.randomUUID() + "@example.test";
    }
    @Test void shouldPersistExpiryCooldownAndConsumeOnlyOnce() {
        String code = service.generateOtp(OtpPurpose.VERIFY_EMAIL, email);
        assertThat(redis.getExpire(OtpPurpose.VERIFY_EMAIL.getPrefix() + email)).isBetween(1L, 600L);
        assertThat(service.isInCooldown(OtpPurpose.VERIFY_EMAIL, email)).isTrue();
        assertThat(service.verifyOtp(OtpPurpose.VERIFY_EMAIL, email, code)).isTrue();
        assertThat(service.verifyOtp(OtpPurpose.VERIFY_EMAIL, email, code)).isFalse();
    }
    @Test void shouldLockAfterFiveWrongAttemptsAndKeepPurposesIsolated() {
        String code = service.generateOtp(OtpPurpose.VERIFY_EMAIL, email);
        for (int i = 0; i < 5; i++) assertThat(service.verifyOtp(OtpPurpose.VERIFY_EMAIL, email, "wrong")).isFalse();
        assertThatThrownBy(() -> service.verifyOtp(OtpPurpose.VERIFY_EMAIL, email, code)).isInstanceOf(AuthException.class);
        assertThat(redis.hasKey(OtpPurpose.VERIFY_EMAIL.getPrefix() + email)).isFalse();
        String reset = service.generateOtp(OtpPurpose.FORGOT_PASSWORD, email);
        assertThat(service.verifyOtp(OtpPurpose.FORGOT_PASSWORD, email, reset)).isTrue();
    }
}
