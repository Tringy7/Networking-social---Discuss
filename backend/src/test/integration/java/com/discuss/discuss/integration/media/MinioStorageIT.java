package com.discuss.discuss.integration.media;

import com.discuss.discuss.service.media.MinioService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** MinioService flow against a mocked client; no MinIO server needed. */
class MinioStorageIT {
    @Test void shouldUploadAndDeleteObjectThroughClient() throws Exception {
        var client = mock(MinioClient.class);
        var service = new MinioService(client);
        ReflectionTestUtils.setField(service, "defaultBucket", "discuss-test");
        String key = "chat/1/attachment.txt";
        byte[] data = "private test attachment".getBytes(java.nio.charset.StandardCharsets.UTF_8);

        service.upload(key, data, "text/plain", Map.of("Cache-Control", "private, no-store"));
        var put = org.mockito.ArgumentCaptor.forClass(PutObjectArgs.class);
        verify(client).putObject(put.capture());
        assertThat(put.getValue().bucket()).isEqualTo("discuss-test");
        assertThat(put.getValue().object()).isEqualTo(key);

        service.deleteFile(key);
        var remove = org.mockito.ArgumentCaptor.forClass(RemoveObjectArgs.class);
        verify(client).removeObject(remove.capture());
        assertThat(remove.getValue().object()).isEqualTo(key);
    }

    @Test void shouldWrapClientFailureOnDelete() throws Exception {
        var client = mock(MinioClient.class);
        doThrow(new RuntimeException("down")).when(client).removeObject(any(RemoveObjectArgs.class));
        var service = new MinioService(client);
        ReflectionTestUtils.setField(service, "defaultBucket", "discuss-test");
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.deleteFile("k"))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("Could not delete file");
    }

    @Test void shouldPreferPublicBaseUrlWhenBuildingFileUrl() {
        var service = new MinioService(mock(MinioClient.class));
        ReflectionTestUtils.setField(service, "endpoint", "http://minio:9000");
        ReflectionTestUtils.setField(service, "defaultBucket", "discuss-media");

        assertThat(service.buildFileUrl("posts/1/a.jpg"))
                .isEqualTo("http://minio:9000/discuss-media/posts/1/a.jpg");

        ReflectionTestUtils.setField(service, "publicBaseUrl", "http://localhost:9000/discuss-media/");
        assertThat(service.buildFileUrl("/posts/1/a.jpg"))
                .isEqualTo("http://localhost:9000/discuss-media/posts/1/a.jpg");
    }
}
