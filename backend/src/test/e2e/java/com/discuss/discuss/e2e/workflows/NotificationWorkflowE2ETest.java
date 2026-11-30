package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class NotificationWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldDeliverCommentNotificationAndAllowOnlyRecipientToReadAndClearIt() throws Exception {
        var owner = registered("owner");
        var commenter = registered("commenter");
        var community = createCommunity(owner.client(), "PUBLIC");
        long postId = publish(owner.client(), community, "Notification workflow");
        assertStatus(post(commenter.client(), "/comments", Map.of("postId", postId, "content", "Notify author")), 201);
        var notificationId = new AtomicLong();
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
            var response = get(owner.client(), "/notifications");
            assertStatus(response, 200);
            for (var item : json.readTree(response.body()).get("content")) {
                if ("POST_COMMENTED".equals(item.get("type").asText())) notificationId.set(item.get("id").asLong());
            }
            assertThat(notificationId.get()).isPositive();
        });
        String path = "/notifications/" + notificationId.get() + "/read";
        assertStatus(send(commenter.client(), "PUT", path, null), 404);
        assertStatus(send(owner.client(), "PUT", path, null), 204);
        assertStatus(send(owner.client(), "PUT", "/notifications/read-all", null), 204);
        var count = get(owner.client(), "/notifications/unread-count");
        assertStatus(count, 200);
        assertThat(json.readTree(count.body()).get("unreadCount").asLong()).isZero();
        assertStatus(send(owner.client(), "DELETE", "/notifications/read", null), 204);
        var remaining = get(owner.client(), "/notifications");
        assertStatus(remaining, 200);
        assertThat(json.readTree(remaining.body()).get("totalElements").asLong()).isZero();
    }
}
