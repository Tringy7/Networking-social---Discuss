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

class AuthenticationWorkflowE2ETest extends AbstractWorkflowE2ETest {

    @Test
    void shouldRegisterVerifyLoginRefreshAndLogoutThroughHttp() throws Exception {
        String username = "e2e_" + java.util.UUID.randomUUID().toString().substring(0, 8);
        String email = username + "@example.test";
        String password = "Test-password-123";
        var cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        var client = HttpClient.newBuilder().cookieHandler(cookies).connectTimeout(Duration.ofSeconds(10)).build();
        assertThat(post(client, "/auth/register", Map.of("username", username, "email", email,
                "password", password, "confirmPassword", password)).statusCode()).isEqualTo(201);
        assertThat(users.findByUsername(username)).isPresent();
        String otp = redis.opsForValue().get(OtpPurpose.VERIFY_EMAIL.getPrefix() + email);
        assertThat(otp).matches("[1-9][0-9]{5}");
        assertThat(post(client, "/auth/verify-email", Map.of("email", email, "code", otp)).statusCode()).isEqualTo(200);
        var login = post(client, "/auth/login", Map.of("username", username, "password", password));
        assertThat(login.statusCode()).isEqualTo(200);
        assertThat(login.headers().allValues("set-cookie")).anySatisfy(cookie
                -> assertThat(cookie).contains("access_token=", "HttpOnly"));
        assertThat(get(client, "/users/me").body()).contains(username, email);
        assertThat(get(client, "/users/me").statusCode()).isEqualTo(200);
        assertThat(post(client, "/auth/refresh", Map.of()).statusCode()).isEqualTo(200);
        assertThat(post(client, "/auth/logout", Map.of()).statusCode()).isEqualTo(200);
        assertThat(get(client, "/users/me").statusCode()).isEqualTo(401);
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            var response = client.send(HttpRequest.newBuilder(URI.create("http://" + MAIL.getHost() + ":" + MAIL.getMappedPort(8025) + "/api/v1/messages")).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(response.body()).contains(email);
        });
    }
}
