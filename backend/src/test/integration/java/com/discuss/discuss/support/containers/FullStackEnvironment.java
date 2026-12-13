package com.discuss.discuss.support.containers;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import java.time.Duration;

/** Disposable real infrastructure (MySQL, Redis, SMTP); object storage is mocked, no development credentials or fixed ports. */
public abstract class FullStackEnvironment {
    /** Object storage is mocked: flows are tested without a MinIO server. */
    @org.springframework.test.context.bean.override.mockito.MockitoBean protected io.minio.MinioClient minioClient;
    protected static final org.testcontainers.containers.MySQLContainer<?> MYSQL = new org.testcontainers.containers.MySQLContainer<>("mysql:8.4")
            .withDatabaseName("discuss_test").withUsername("discuss_test").withPassword("test-only-password")
            .withStartupTimeout(Duration.ofMinutes(3));
    protected static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7.4-alpine").withExposedPorts(6379);
    protected static final GenericContainer<?> MAIL = new GenericContainer<>("axllent/mailpit:v1.27")
            .withExposedPorts(1025, 8025).waitingFor(Wait.forHttp("/livez").forPort(8025));
    static {
        org.testcontainers.lifecycle.Startables.deepStart(java.util.stream.Stream.of(MYSQL, REDIS, MAIL)).join();
    }
    @DynamicPropertySource static void infrastructure(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", () -> "jdbc:mysql://" + MYSQL.getHost() + ":" + MYSQL.getMappedPort(3306) + "/discuss_test?allowPublicKeyRetrieval=true&useSSL=false");
        properties.add("spring.datasource.username", () -> "discuss_test");
        properties.add("spring.datasource.password", () -> "test-only-password");
        properties.add("spring.data.redis.host", REDIS::getHost);
        properties.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
        properties.add("spring.data.redis.password", () -> "");
        properties.add("jwt.secret", () -> "ZGlzY3Vzcy10ZXN0LW9ubHkta2V5LTMyaHl0ZXMtbG9uZy1zZWNyZXQ=");
        properties.add("spring.mail.host", MAIL::getHost);
        properties.add("spring.mail.port", () -> MAIL.getMappedPort(1025));
    }
}

