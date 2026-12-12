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

class ChatWorkflowE2ETest extends AbstractWorkflowE2ETest {

    @Test
    void shouldDeliverChatEventsAfterAuthenticatedWebSocketHandshake() throws Exception {
        String suffix = java.util.UUID.randomUUID().toString().substring(0, 8);
        String aliceName = "alice_" + suffix;
        String bobName = "bob_" + suffix;
        var alice = account(aliceName);
        var bob = account(bobName);
        var events = new java.util.concurrent.LinkedBlockingQueue<String>();
        var listener = new WebSocket.Listener() {
            final StringBuilder pending = new StringBuilder();

            @Override
            public void onOpen(WebSocket socket) {
                socket.request(1);
            }

            @Override
            public java.util.concurrent.CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
                pending.append(data);
                if (last) {
                    events.add(pending.toString());
                    pending.setLength(0);
                }
                socket.request(1);
                return null;
            }
        };
        var socket = bob.newWebSocketBuilder().header("Origin", "http://localhost:5173")
                .buildAsync(URI.create("ws://localhost:" + port + "/chat/events"), listener).get(10, java.util.concurrent.TimeUnit.SECONDS);
        try {
            assertThat(events.poll(10, java.util.concurrent.TimeUnit.SECONDS)).contains("ready");
            var opened = post(alice, "/chat/requests", Map.of("username", bobName, "text", "first message", "clientId", 1));
            assertThat(opened.statusCode()).isEqualTo(200);
            long conversation = json.readTree(opened.body()).get("id").asLong();
            assertThat(json.readTree(opened.body()).get("status").asText()).isEqualTo("ACCEPTED");
            assertThat(events.poll(10, java.util.concurrent.TimeUnit.SECONDS)).contains("chat", "\"conversationId\":" + conversation);
        } finally {
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "test complete").get(5, java.util.concurrent.TimeUnit.SECONDS);
        }
    }

    @Test
    void shouldDeduplicateRetriedMessagesAndExposeHistoryToRecipient() throws Exception {
        String suffix = java.util.UUID.randomUUID().toString().substring(0, 8);
        String aliceName = "alice_" + suffix;
        String bobName = "bob_" + suffix;
        var alice = account(aliceName);
        var bob = account(bobName);
        var opened = post(alice, "/chat/requests", Map.of("username", bobName, "text", "first message", "clientId", 1));
        assertThat(opened.statusCode()).isEqualTo(200);
        long conversation = json.readTree(opened.body()).get("id").asLong();
        assertThat(json.readTree(opened.body()).get("status").asText()).isEqualTo("ACCEPTED");
        var detail = get(bob, "/chat/" + conversation);
        assertStatus(detail, 200);
        assertThat(json.readTree(detail.body()).get("id").asLong()).isEqualTo(conversation);
        var first = sendChatMessage(alice, conversation, "retry-safe reply", 2);
        var retry = sendChatMessage(alice, conversation, "retry-safe reply", 2);
        assertThat(first.get("type").asText()).isEqualTo("chat.send.result");
        assertThat(first.get("error").isNull()).isTrue();
        assertThat(retry.get("error").isNull()).isTrue();
        assertThat(first.get("message").get("id")).isEqualTo(retry.get("message").get("id"));
        var history = get(bob, "/chat/" + conversation + "/messages");
        assertThat(history.statusCode()).isEqualTo(200);
        assertThat(json.readTree(history.body()).size()).isEqualTo(2);
        assertThat(history.body()).contains("first message", "retry-safe reply");
        assertThat(post(alice, "/chat/requests", Map.of("username", aliceName, "text", "self", "clientId", 3)).statusCode()).isEqualTo(400);
    }

    private tools.jackson.databind.JsonNode sendChatMessage(HttpClient client, long conversation,
                                                              String text, long clientId) throws Exception {
        var result = new java.util.concurrent.LinkedBlockingQueue<String>();
        var listener = new WebSocket.Listener() {
            private final StringBuilder pending = new StringBuilder();

            @Override
            public void onOpen(WebSocket socket) {
                socket.request(1);
            }

            @Override
            public java.util.concurrent.CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
                pending.append(data);
                if (last) {
                    result.add(pending.toString());
                    pending.setLength(0);
                }
                socket.request(1);
                return null;
            }
        };
        var socket = client.newWebSocketBuilder().header("Origin", "http://localhost:5173")
                .buildAsync(URI.create("ws://localhost:" + port + "/chat/events"), listener)
                .get(10, java.util.concurrent.TimeUnit.SECONDS);
        try {
            assertThat(result.poll(10, java.util.concurrent.TimeUnit.SECONDS)).contains("ready");
            String command = json.writeValueAsString(Map.of("type", "chat.send", "conversationId", conversation,
                    "message", Map.of("text", text, "clientId", clientId)));
            socket.sendText(command, true).get(10, java.util.concurrent.TimeUnit.SECONDS);
            var response = result.poll(10, java.util.concurrent.TimeUnit.SECONDS);
            assertThat(response).isNotNull();
            return json.readTree(response);
        } finally {
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "test complete").get(5, java.util.concurrent.TimeUnit.SECONDS);
        }
    }

    @Test
    void shouldRejectAnonymousWebSocketHandshake() {
        assertRejectedHandshake(HttpClient.newHttpClient(), "http://localhost:5173", 401);
    }

    @Test
    void shouldRejectAuthenticatedWebSocketHandshakeFromUntrustedOrigin() throws Exception {
        var user = registered("socket");
        assertRejectedHandshake(user.client(), "https://untrusted.example.test", 403);
    }

    private void assertRejectedHandshake(HttpClient client, String origin, int status) {
        var error = catchThrowable(() -> {
            var socket = client.newWebSocketBuilder().header("Origin", origin)
                    .buildAsync(URI.create("ws://localhost:" + port + "/chat/events"), new WebSocket.Listener() {})
                    .get(10, java.util.concurrent.TimeUnit.SECONDS);
            socket.abort();
        });
        assertThat(error).isInstanceOf(java.util.concurrent.ExecutionException.class);
        assertThat(error.getCause()).isInstanceOfSatisfying(WebSocketHandshakeException.class,
                rejected -> assertThat(rejected.getResponse().statusCode()).isEqualTo(status));
    }
}
