package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import static org.assertj.core.api.Assertions.assertThat;

class MediaWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldUploadAvatarAndPersistItsUrl() throws Exception {
        var owner = registered("avatar");
        var png = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(512, 300, BufferedImage.TYPE_INT_RGB), "png", png);
        String boundary = "discuss_" + java.util.UUID.randomUUID();
        var body = new ByteArrayOutputStream();
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"avatar.png\""
                + "\r\nContent-Type: image/png\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(png.toByteArray());
        body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        var response = owner.client().send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/users/me/avatar"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary).timeout(Duration.ofSeconds(20))
                .PUT(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build(), HttpResponse.BodyHandlers.ofString());
        assertStatus(response, 200);
        String url = json.readTree(response.body()).get("profile").get("avatar").asText();
        assertThat(url).isNotBlank();
        var persisted = get(owner.client(), "/users/me");
        assertStatus(persisted, 200);
        assertThat(json.readTree(persisted.body()).get("profile").get("avatar").asText()).isEqualTo(url);
        // Object storage is mocked: verify the image was handed to MinIO instead of reading it back.
        org.mockito.Mockito.verify(minioClient, org.mockito.Mockito.atLeastOnce()).putObject(org.mockito.ArgumentMatchers.any(io.minio.PutObjectArgs.class));
    }
}
