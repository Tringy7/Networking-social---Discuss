package com.discuss.discuss.integration.media;

import com.discuss.discuss.service.media.MinioService;
import io.minio.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import static org.assertj.core.api.Assertions.*;

class MinioStorageIT {
    @Test void shouldUploadReadAndDeletePrivateObject() throws Exception {
        try (var container = new GenericContainer<>(System.getProperty("discuss.test.minio.image", "discuss-minio:local"))
                .withEnv("MINIO_ROOT_USER", "discuss-test")
                .withEnv("MINIO_ROOT_PASSWORD", "discuss-test-secret")
                .withCommand("server", "/data").withExposedPorts(9000)
                .waitingFor(Wait.forHttp("/minio/health/ready").forPort(9000))) {
            container.start();
            String endpoint = "http://" + container.getHost() + ":" + container.getMappedPort(9000);
            var client = MinioClient.builder().endpoint(endpoint).credentials("discuss-test", "discuss-test-secret").build();
            client.makeBucket(MakeBucketArgs.builder().bucket("discuss-test").build());
            var service = new MinioService(client);
            ReflectionTestUtils.setField(service, "defaultBucket", "discuss-test");
            String key = "chat/1/attachment.txt";
            byte[] data = "private test attachment".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            service.upload(key, data, "text/plain", java.util.Map.of("Cache-Control", "private, no-store"));
            try (var input = client.getObject(GetObjectArgs.builder().bucket("discuss-test").object(key).build())) {
                assertThat(input.readAllBytes()).isEqualTo(data);
            }
            assertThat(client.statObject(StatObjectArgs.builder().bucket("discuss-test").object(key).build()).size()).isEqualTo(data.length);
            service.deleteFile(key);
            assertThatThrownBy(() -> client.statObject(StatObjectArgs.builder().bucket("discuss-test").object(key).build()))
                    .isInstanceOf(io.minio.errors.ErrorResponseException.class);
        }
    }
}
