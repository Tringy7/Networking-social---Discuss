package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class PostWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldPublishEditSaveDeleteAndRestoreOwnPost() throws Exception {
        var author = registered("author");
        var community = createCommunity(author.client(), "PUBLIC");
        long id = publish(author.client(), community, "Original title");
        String path = "/posts/" + id;
        assertStatus(send(author.client(), "PATCH", path, Map.of("communityName", community.name(),
                "title", "Updated title", "content", "Updated content", "type", "TEXT")), 200);
        var detail = get(author.client(), path);
        assertStatus(detail, 200);
        assertThat(json.readTree(detail.body()).get("title").asText()).isEqualTo("Updated title");
        assertStatus(send(author.client(), "PUT", path + "/save", null), 200);
        assertStatus(send(author.client(), "PUT", path + "/save", null), 200);
        var saved = get(author.client(), "/posts/saved");
        assertStatus(saved, 200);
        assertThat(json.readTree(saved.body()).get("totalElements").asLong()).isEqualTo(1);
        assertStatus(send(author.client(), "DELETE", path, null), 200);
        assertStatus(get(author.client(), path), 404);
        var trash = get(author.client(), "/posts/trash");
        assertStatus(trash, 200);
        assertThat(trash.body()).contains("Updated title");
        var restored = post(author.client(), path + "/restore", Map.of());
        assertStatus(restored, 200);
        assertThat(json.readTree(restored.body()).get("status").asText()).isEqualTo("PUBLISHED");
    }
}
