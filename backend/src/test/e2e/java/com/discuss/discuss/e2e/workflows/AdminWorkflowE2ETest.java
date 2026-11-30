package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class AdminWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldRestrictAdminAccessAndEnforceCommunityLockUntilUnlock() throws Exception {
        var owner = registered("owner");
        var admin = administrator();
        var community = createCommunity(owner.client(), "PUBLIC");
        assertStatus(get(owner.client(), "/admin/stats"), 403);
        assertStatus(get(admin.client(), "/admin/stats"), 200);
        String path = "/admin/communities/" + community.id();
        assertStatus(send(admin.client(), "PATCH", path + "/lock", null), 200);
        var locked = get(owner.client(), "/communities/" + community.name());
        assertStatus(locked, 403);
        assertThat(locked.body()).contains("COMMUNITY_LOCKED");
        assertStatus(send(admin.client(), "PATCH", path + "/unlock", null), 200);
        assertStatus(get(owner.client(), "/communities/" + community.name()), 200);
    }
}
