package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.DiscussApplication;
import com.discuss.discuss.enums.OtpPurpose;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.support.containers.FullStackEnvironment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import static org.assertj.core.api.Assertions.*;
import static org.awaitility.Awaitility.await;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;

class CrossModuleWorkflowE2ETest extends AbstractWorkflowE2ETest {

    @Test
    void shouldPublishCommentNotifyAndReviewReportAcrossCommunityRoles() throws Exception {
        String suffix = java.util.UUID.randomUUID().toString().substring(0, 8);
        var owner = account("owner_" + suffix);
        var member = account("member_" + suffix);
        var categories = get(owner, "/categories");
        assertThat(categories.statusCode()).isEqualTo(200);
        long category = json.readTree(categories.body()).get(0).get("id").asLong();
        String community = "flow_" + suffix;
        assertThat(post(owner, "/communities", Map.of("name", community, "description", "Workflow testing",
                "categoryId", category, "visibility", "PUBLIC")).statusCode()).isEqualTo(201);
        assertThat(post(member, "/communities/" + community + "/members", Map.of()).statusCode()).isEqualTo(201);
        var published = post(owner, "/posts", Map.of("communityName", community, "title", "Workflow post", "type", "TEXT", "content", "Test content"));
        assertThat(published.statusCode()).isEqualTo(201);
        long postId = json.readTree(published.body()).get("id").asLong();
        var comment = post(member, "/comments", Map.of("postId", postId, "content", "Workflow comment"));
        assertThat(comment.statusCode()).isEqualTo(201);
        long commentId = json.readTree(comment.body()).get("id").asLong();
        assertThat(post(owner, "/comments", Map.of("postId", postId, "parentId", commentId, "content", "Workflow reply")).statusCode()).isEqualTo(201);
        await().atMost(Duration.ofSeconds(20)).untilAsserted(()
                -> assertThat(get(owner, "/notifications").body()).contains("POST_COMMENTED"));
        await().atMost(Duration.ofSeconds(20)).untilAsserted(()
                -> assertThat(get(member, "/notifications").body()).contains("COMMENT_REPLIED"));
        var report = post(member, "/reports", Map.of("targetType", "POST", "targetId", postId, "reason", "SPAM"));
        assertThat(report.statusCode()).isEqualTo(201);
        long reportId = json.readTree(report.body()).get("id").asLong();
        var resolution = owner.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/communities/" + community + "/reports/POST/" + reportId + "/reject"))
                .header("Content-Type", "application/json").method("PATCH", HttpRequest.BodyPublishers.ofString("{\"resolutionNote\":\"No violation in workflow fixture\"}"))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertThat(resolution.statusCode()).isBetween(200, 204);
        assertThat(resolution.body()).contains("REJECTED", "No violation in workflow fixture");
        var mine = get(member, "/reports/me?type=POST");
        assertThat(mine.statusCode()).isEqualTo(200);
        assertThat(mine.body()).contains("REJECTED");
    }
}
