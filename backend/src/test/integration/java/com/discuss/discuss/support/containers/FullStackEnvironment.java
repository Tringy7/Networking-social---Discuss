package com.discuss.discuss.support.containers;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import java.time.Duration;

/** Disposable real infrastructure; no development credentials or published fixed ports. */
public abstract class FullStackEnvironment {
    protected static final org.testcontainers.containers.MySQLContainer<?> MYSQL = new org.testcontainers.containers.MySQLContainer<>("mysql:8.4")
            .withDatabaseName("discuss_test").withUsername("discuss_test").withPassword("test-only-password")
            .withStartupTimeout(Duration.ofMinutes(3));
    protected static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7.4-alpine").withExposedPorts(6379);
    protected static final GenericContainer<?> MINIO = new GenericContainer<>(System.getProperty("discuss.test.minio.image", "discuss-minio:local"))
            .withEnv("MINIO_ROOT_USER", "discuss-test").withEnv("MINIO_ROOT_PASSWORD", "discuss-test-secret")
            .withCommand("server", "/data").withExposedPorts(9000)
            .waitingFor(Wait.forHttp("/minio/health/ready").forPort(9000));
    protected static final GenericContainer<?> MAIL = new GenericContainer<>("axllent/mailpit:v1.27")
            .withExposedPorts(1025, 8025).waitingFor(Wait.forHttp("/livez").forPort(8025));
    static {
        org.testcontainers.lifecycle.Startables.deepStart(java.util.stream.Stream.of(MYSQL, REDIS, MINIO, MAIL)).join();
    }
    @DynamicPropertySource static void infrastructure(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", () -> "jdbc:mysql://" + MYSQL.getHost() + ":" + MYSQL.getMappedPort(3306) + "/discuss_test?allowPublicKeyRetrieval=true&useSSL=false");
        properties.add("spring.datasource.username", () -> "discuss_test");
        properties.add("spring.datasource.password", () -> "test-only-password");
        properties.add("spring.data.redis.host", REDIS::getHost);
        properties.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
        properties.add("spring.data.redis.password", () -> "");
        properties.add("minio.endpoint", () -> "http://" + MINIO.getHost() + ":" + MINIO.getMappedPort(9000));
        properties.add("minio.access-key", () -> "discuss-test");
        properties.add("minio.secret-key", () -> "discuss-test-secret");
        properties.add("minio.bucket", () -> "discuss-test");
        properties.add("jwt.secret", () -> "ZGlzY3Vzcy10ZXN0LW9ubHkta2V5LTMyaHl0ZXMtbG9uZy1zZWNyZXQ=");
        properties.add("spring.mail.host", MAIL::getHost);
        properties.add("spring.mail.port", () -> MAIL.getMappedPort(1025));
    }
}
