package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class ReportWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldRejectDuplicateReportAndExposeCommunityReviewToReporter() throws Exception {
        var owner = registered("owner");
        var reporter = registered("reporter");
        var community = createCommunity(owner.client(), "PUBLIC");
        long postId = publish(owner.client(), community, "Report workflow");
        var body = Map.of("targetType", "POST", "targetId", postId, "reason", "SPAM");
        var report = post(reporter.client(), "/reports", body);
        assertStatus(report, 201);
        long reportId = json.readTree(report.body()).get("id").asLong();
        assertStatus(post(reporter.client(), "/reports", body), 409);
        var reviewed = send(owner.client(), "PATCH", "/communities/" + community.name()
                + "/reports/POST/" + reportId + "/reject", Map.of("resolutionNote", "No violation"));
        assertStatus(reviewed, 200);
        assertThat(json.readTree(reviewed.body()).get("status").asText()).isEqualTo("REJECTED");
        var mine = get(reporter.client(), "/reports/me?type=POST");
        assertStatus(mine, 200);
        assertThat(json.readTree(mine.body()).get("content").get(0).get("status").asText()).isEqualTo("REJECTED");
    }
}
