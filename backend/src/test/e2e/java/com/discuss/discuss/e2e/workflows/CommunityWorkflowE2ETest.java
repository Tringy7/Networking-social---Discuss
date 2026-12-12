package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class CommunityWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldCreateJoinAndLeavePublicCommunity() throws Exception {
        var owner = registered("owner");
        var member = registered("member");
        var community = createCommunity(owner.client(), "PUBLIC");
        assertStatus(post(member.client(), "/communities/" + community.name() + "/members", Map.of()), 201);
        var detail = get(member.client(), "/communities/" + community.name());
        assertStatus(detail, 200);
        assertThat(json.readTree(detail.body()).get("currentUserRole").asText()).isEqualTo("MEMBER");
        assertStatus(send(member.client(), "DELETE", "/communities/" + community.name() + "/members/me", null), 200);
        var joined = get(member.client(), "/users/me/communities/joined");
        assertStatus(joined, 200);
        assertThat(json.readTree(joined.body()).get("totalElements").asLong()).isZero();
    }
}
