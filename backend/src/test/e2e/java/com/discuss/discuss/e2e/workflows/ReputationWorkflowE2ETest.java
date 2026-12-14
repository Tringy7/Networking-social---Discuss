package com.discuss.discuss.e2e.workflows;

import com.discuss.discuss.e2e.support.AbstractWorkflowE2ETest;
import org.junit.jupiter.api.Test;
import java.net.http.HttpClient;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

class ReputationWorkflowE2ETest extends AbstractWorkflowE2ETest {
    @Test
    void shouldUpdateAuthorsReputationWhenPeerChangesAndRemovesVote() throws Exception {
        var author = registered("author");
        var voter = registered("voter");
        var community = createCommunity(author.client(), "PUBLIC");
        long id = publish(author.client(), community, "Reputation workflow");
        assertScore(author.client(), 0);
        assertStatus(send(voter.client(), "PUT", "/posts/" + id + "/vote", Map.of("type", "UP")), 200);
        assertScore(author.client(), 2);
        assertStatus(send(voter.client(), "PUT", "/posts/" + id + "/vote", Map.of("type", "DOWN")), 200);
        assertScore(author.client(), -1);
        assertStatus(send(voter.client(), "DELETE", "/posts/" + id + "/vote", null), 200);
        assertScore(author.client(), 0);
    }

    private void assertScore(HttpClient author, long score) throws Exception {
        var response = get(author, "/users/me");
        assertStatus(response, 200);
        assertThat(json.readTree(response.body()).get("reputation").get("score").asLong()).isEqualTo(score);
    }
}
