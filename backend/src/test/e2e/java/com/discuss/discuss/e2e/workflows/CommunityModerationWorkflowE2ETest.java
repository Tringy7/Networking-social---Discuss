package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class CommunityModerationWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldApprovePrivateMemberPromoteModeratorAndTransferOwnership() throws Exception {
        var owner = registered("owner");
        var applicant = registered("applicant");
        var community = createCommunity(owner.client(), "PRIVATE");
        String base = "/communities/" + community.name();
        assertStatus(post(applicant.client(), base + "/members", Map.of()), 202);
        var queue = get(owner.client(), base + "/join-requests");
        assertStatus(queue, 200);
        long id = json.readTree(queue.body()).get("content").get(0).get("id").asLong();
        assertStatus(send(applicant.client(), "PATCH", base + "/join-requests/" + id, Map.of("approved", true)), 403);
        var approval = send(owner.client(), "PATCH", base + "/join-requests/" + id, Map.of("approved", true));
        assertStatus(approval, 200);
        assertThat(json.readTree(approval.body()).get("status").asText()).isEqualTo("APPROVED");
        assertStatus(send(owner.client(), "PUT", base + "/moderators/" + applicant.username(), null), 200);
        assertStatus(send(owner.client(), "PUT", base + "/owner", Map.of("username", applicant.username())), 204);
        var detail = get(owner.client(), base);
        assertStatus(detail, 200);
        assertThat(json.readTree(detail.body()).get("currentUserRole").asText()).isEqualTo("MODERATOR");
        var newOwner = get(applicant.client(), base);
        assertStatus(newOwner, 200);
        assertThat(json.readTree(newOwner.body()).get("currentUserRole").asText()).isEqualTo("OWNER");
    }
}
