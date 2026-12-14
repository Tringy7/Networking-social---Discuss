package com.discuss.discuss.integration.repository;

import com.discuss.discuss.DiscussApplication;
import com.discuss.discuss.entity.Conversation;
import com.discuss.discuss.repository.chat.ConversationRepository;
import com.discuss.discuss.support.containers.FullStackEnvironment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.UUID;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(classes = DiscussApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.config.location=classpath:application-test.yml")
class ConversationRepositoryIT extends FullStackEnvironment {
    @Autowired ConversationRepository conversations;
    @Autowired PlatformTransactionManager manager;
    @Test void shouldRollbackConversationWhenTransactionFails() {
        String key = UUID.randomUUID().toString();
        assertThatThrownBy(() -> new TransactionTemplate(manager).execute(status -> {
            conversations.saveAndFlush(direct(key));
            throw new IllegalStateException("abort workflow");
        })).isInstanceOf(IllegalStateException.class).hasMessage("abort workflow");
        assertThat(conversations.findByDirectKey(key)).isEmpty();
    }
    @Test void shouldEnforceOneDirectConversationAcrossIndependentTransactions() throws Exception {
        String key = UUID.randomUUID().toString();
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<Boolean> insert = () -> {
                ready.countDown();
                if (!start.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("start barrier timed out");
                try {
                    new TransactionTemplate(manager).execute(status -> conversations.saveAndFlush(direct(key)));
                    return true;
                } catch (org.springframework.dao.DataIntegrityViolationException duplicate) {
                    return false;
                }
            };
            var first = pool.submit(insert);
            var second = pool.submit(insert);
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            assertThat(java.util.List.of(first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
            assertThat(conversations.findByDirectKey(key)).isPresent();
            assertThat(conversations.findAll().stream().filter(c -> key.equals(c.getDirectKey())).count()).isEqualTo(1);
        } finally {
            start.countDown();
            conversations.findByDirectKey(key).ifPresent(conversations::delete);
        }
    }
    Conversation direct(String key) {
        var conversation = new Conversation();
        conversation.setKind(Conversation.Kind.DIRECT);
        conversation.setDirectKey(key);
        return conversation;
    }
}
