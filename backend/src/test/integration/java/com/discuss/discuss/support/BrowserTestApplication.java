package com.discuss.discuss.support;

import com.discuss.discuss.DiscussApplication;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.service.user.UserProfileService;
import com.discuss.discuss.service.user.UserPrivacyService;
import com.discuss.discuss.support.containers.FullStackEnvironment;
import org.springframework.boot.SpringApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.HashMap;

/** Local browser harness. Only test classes can launch this application. */
public class BrowserTestApplication extends FullStackEnvironment {
    public static void main(String[] args) {
        var properties = new HashMap<String, Object>();
        properties.put("spring.config.location", "classpath:application-test.yml");
        properties.put("spring.profiles.active", "test");
        properties.put("server.port", "18080");
        properties.put("spring.datasource.url", "jdbc:mysql://" + MYSQL.getHost() + ":" + MYSQL.getMappedPort(3306) + "/discuss_test?allowPublicKeyRetrieval=true&useSSL=false");
        properties.put("spring.datasource.username", "discuss_test");
        properties.put("spring.datasource.password", "test-only-password");
        properties.put("spring.data.redis.host", REDIS.getHost());
        properties.put("spring.data.redis.port", REDIS.getMappedPort(6379));
        properties.put("spring.data.redis.password", "");
        properties.put("minio.enabled", "false");
        properties.put("spring.mail.host", MAIL.getHost());
        properties.put("spring.mail.port", MAIL.getMappedPort(1025));
        properties.put("jwt.secret", "ZGlzY3Vzcy10ZXN0LW9ubHkta2V5LTMyaHl0ZXMtbG9uZy1zZWNyZXQ=");
        var application = new SpringApplication(DiscussApplication.class);
        application.addInitializers(ctx -> ((org.springframework.context.support.GenericApplicationContext) ctx)
                .registerBean("minioClient", io.minio.MinioClient.class, () -> org.mockito.Mockito.mock(io.minio.MinioClient.class)));
        // Command-line properties outrank inherited host environment configuration.
        var context = application.run(properties.entrySet().stream()
                .map(entry -> "--" + entry.getKey() + "=" + entry.getValue()).toArray(String[]::new));
        var users = context.getBean(UserRepository.class);
        var encoder = context.getBean(PasswordEncoder.class);
        for (String name : new String[]{"browser_alice", "browser_bob", "browser_admin"}) {
            User user = users.save(User.builder().username(name).email(name + "@example.test")
                    .password(encoder.encode("Browser-test-123"))
                    .provider(Provider.LOCAL).status(UserStatus.ACTIVE)
                    .role(name.endsWith("admin") ? UserRole.ADMIN : UserRole.USER).build());
            context.getBean(UserProfileService.class).createProfileIfAbsent(user, name);
            context.getBean(UserPrivacyService.class).createDefaultPrivacy(user);
        }
        System.out.println("DISCUSS_BROWSER_TEST_READY");
    }
}

