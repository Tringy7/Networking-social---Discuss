package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class CommentWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldCreateReplyEditAndDeleteCommentWithAuthorPermissions() throws Exception {
        var author = registered("author");
        var peer = registered("peer");
        var community = createCommunity(author.client(), "PUBLIC");
        long postId = publish(author.client(), community, "Comment workflow");
        var root = post(author.client(), "/comments", Map.of("postId", postId, "content", "Root"));
        assertStatus(root, 201);
        long id = json.readTree(root.body()).get("id").asLong();
        var reply = post(peer.client(), "/comments", Map.of("postId", postId, "parentId", id, "content", "Reply"));
        assertStatus(reply, 201);
        assertThat(json.readTree(reply.body()).get("parentId").asLong()).isEqualTo(id);
        assertStatus(send(peer.client(), "PATCH", "/comments/" + id, Map.of("content", "Forbidden edit")), 403);
        assertStatus(send(author.client(), "PATCH", "/comments/" + id, Map.of("content", "Updated root")), 200);
        var comments = get(author.client(), "/posts/" + postId + "/comments");
        assertStatus(comments, 200);
        assertThat(comments.body()).contains("Updated root", "Reply").doesNotContain("Forbidden edit");
        assertStatus(send(author.client(), "DELETE", "/comments/" + id, null), 200);
        var deleted = get(peer.client(), "/posts/" + postId + "/comments");
        assertStatus(deleted, 200);
        assertThat(deleted.body()).doesNotContain("Updated root");
    }
}
