package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class UserProfileWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldUpdateProfileAndHidePrivateFieldsFromAnotherAccount() throws Exception {
        var owner = registered("profile");
        var viewer = registered("viewer");
        assertStatus(send(owner.client(), "PATCH", "/users/me/profile", Map.of("displayName", "Workflow profile",
                "location", "Secret city", "dateOfBirth", "2000-01-02")), 200);
        assertStatus(send(owner.client(), "PATCH", "/users/me/settings/privacy",
                Map.of("showLocation", false, "showDateOfBirth", false)), 200);
        var own = get(owner.client(), "/users/me");
        assertStatus(own, 200);
        assertThat(json.readTree(own.body()).get("profile").get("location").asText()).isEqualTo("Secret city");
        var publicView = get(viewer.client(), "/users/by-username/" + owner.username());
        assertStatus(publicView, 200);
        assertThat(publicView.body()).contains("Workflow profile").doesNotContain("Secret city", "02/01/2000");
    }
}
