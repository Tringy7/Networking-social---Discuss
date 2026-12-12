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
    void shouldUploadAvatarPersistItsUrlAndReadRealStoredImage() throws Exception {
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
        var stored = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20)).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
        assertThat(stored.statusCode()).isEqualTo(200);
        var decoded = ImageIO.read(new java.io.ByteArrayInputStream(stored.body()));
        assertThat(decoded).isNotNull();
        assertThat(decoded.getWidth()).isEqualTo(256);
        assertThat(decoded.getHeight()).isEqualTo(256);
    }
}
