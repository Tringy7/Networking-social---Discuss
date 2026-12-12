package com.discuss.discuss.e2e.support;

import com.discuss.discuss.DiscussApplication;
import com.discuss.discuss.enums.OtpPurpose;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.support.containers.FullStackEnvironment;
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

@ActiveProfiles("test")
@SpringBootTest(classes = DiscussApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.config.location=classpath:application-test.yml")
public abstract class AbstractWorkflowE2ETest extends FullStackEnvironment {

    protected record RegisteredAccount(String username, HttpClient client) {}
    protected record CommunityFixture(String name, long id) {}

    protected String unique(String prefix) {
        return prefix + "_" + java.util.UUID.randomUUID().toString().substring(0, 8);
    }

    protected RegisteredAccount registered(String prefix) throws Exception {
        String username = unique(prefix);
        return new RegisteredAccount(username, account(username));
    }

    protected RegisteredAccount administrator() throws Exception {
        var account = registered("admin");
        var user = users.findByUsername(account.username()).orElseThrow();
        user.setRole(com.discuss.discuss.enums.UserRole.ADMIN);
        users.saveAndFlush(user);
        assertStatus(post(account.client(), "/auth/login", Map.of("username", account.username(),
                "password", "Test-password-123")), 200);
        return account;
    }

    protected CommunityFixture createCommunity(HttpClient owner, String visibility) throws Exception {
        var categories = get(owner, "/categories");
        assertStatus(categories, 200);
        long category = json.readTree(categories.body()).get(0).get("id").asLong();
        String name = unique("flow");
        var created = post(owner, "/communities", Map.of("name", name, "description", "Workflow fixture",
                "categoryId", category, "visibility", visibility));
        assertStatus(created, 201);
        return new CommunityFixture(name, json.readTree(created.body()).get("id").asLong());
    }

    protected long publish(HttpClient author, CommunityFixture community, String title) throws Exception {
        var response = post(author, "/posts", Map.of("communityName", community.name(),
                "title", title, "type", "TEXT", "content", "Workflow content"));
        assertStatus(response, 201);
        return json.readTree(response.body()).get("id").asLong();
    }

    protected HttpResponse<String> send(HttpClient client, String method, String path, Object body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json").timeout(Duration.ofSeconds(20))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    protected void assertStatus(HttpResponse<String> response, int expected) {
        assertThat(response.statusCode()).withFailMessage("Expected HTTP %s, got %s: %s",
                expected, response.statusCode(), response.body()).isEqualTo(expected);
    }

    @Value("${local.server.port}")
    protected int port;
    @Autowired
    @org.springframework.beans.factory.annotation.Qualifier("redisTemplate")
    protected RedisTemplate<String, String> redis;
    @Autowired
    protected UserRepository users;
    protected final JsonMapper json = JsonMapper.builder().build();

    protected HttpClient account(String username) throws Exception {
        var client = HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();
        String email = username + "@example.test";
        assertThat(post(client, "/auth/register", Map.of("username", username, "email", email,
                "password", "Test-password-123", "confirmPassword", "Test-password-123")).statusCode()).isEqualTo(201);
        String code = redis.opsForValue().get(OtpPurpose.VERIFY_EMAIL.getPrefix() + email);
        assertThat(code).isNotBlank();
        assertThat(post(client, "/auth/verify-email", Map.of("email", email, "code", code)).statusCode()).isEqualTo(200);
        assertThat(post(client, "/auth/login", Map.of("username", username, "password", "Test-password-123")).statusCode()).isEqualTo(200);
        return client;
    }

    protected HttpResponse<String> post(HttpClient client, String path, Object body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json").timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build(), HttpResponse.BodyHandlers.ofString());
    }

    protected HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET()
                .timeout(Duration.ofSeconds(20)).build(), HttpResponse.BodyHandlers.ofString());
    }
}
