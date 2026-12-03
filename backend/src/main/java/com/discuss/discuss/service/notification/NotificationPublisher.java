package com.discuss.discuss.service.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class NotificationPublisher extends TextWebSocketHandler {
    public static final String IDENTITY = NotificationPublisher.class.getName() + ".identity";

    public record Identity(long userId, Jwt token) {}
    record Changed(long recipientId, Long notificationId) {}
    private record Client(WebSocketSession session, Jwt token) {}

    private final JwtDecoder decoder;
    private final Map<Long, Map<String, Client>> sessions = new ConcurrentHashMap<>();

    public NotificationPublisher(@Qualifier("jwtDecoder") JwtDecoder decoder) {
        this.decoder = decoder;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        if (!(session.getAttributes().get(IDENTITY) instanceof Identity identity)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        Client client = new Client(new ConcurrentWebSocketSessionDecorator(session, 5000, 65536), identity.token());
        sessions.compute(identity.userId(), (id, existing) -> {
            Map<String, Client> clients = existing == null ? new ConcurrentHashMap<>() : existing;
            clients.put(session.getId(), client);
            return clients;
        });
        send(identity.userId(), client, new TextMessage("{\"type\":\"ready\"}"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        session.close(CloseStatus.POLICY_VIOLATION);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        if (session.getAttributes().get(IDENTITY) instanceof Identity identity) {
            remove(identity.userId(), session.getId());
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable error) throws IOException {
        afterConnectionClosed(session, CloseStatus.SERVER_ERROR);
        session.close(CloseStatus.SERVER_ERROR);
    }

    @Async
    @TransactionalEventListener
    public void onNotificationChanged(Changed event) {
        Map<String, Client> clients = sessions.get(event.recipientId());
        if (clients == null) {
            return;
        }
        TextMessage message = event.notificationId() == null
                ? new TextMessage("{\"type\":\"notification.changed\"}")
                : new TextMessage("{\"type\":\"notification.created\",\"notificationId\":\"" + event.notificationId() + "\"}");
        clients.values().forEach(client -> send(event.recipientId(), client, message));
    }

    private void send(long userId, Client client, TextMessage message) {
        CloseStatus status;
        try {
            Instant expiresAt = client.token().getExpiresAt();
            if (expiresAt == null || !expiresAt.isAfter(Instant.now())) {
                throw new JwtException("Expired token");
            }
            decoder.decode(client.token().getTokenValue());
            client.session().sendMessage(message);
            return;
        } catch (JwtException denied) {
            status = CloseStatus.POLICY_VIOLATION;
        } catch (IOException | RuntimeException failure) {
            log.debug("Notification WebSocket delivery failed", failure);
            status = CloseStatus.SERVER_ERROR;
        }
        remove(userId, client.session().getId());
        try {
            client.session().close(status);
        } catch (IOException | RuntimeException failure) {
            log.debug("Notification WebSocket close failed", failure);
        }
    }

    private void remove(long userId, String sessionId) {
        sessions.computeIfPresent(userId, (id, clients) -> {
            clients.remove(sessionId);
            return clients.isEmpty() ? null : clients;
        });
    }
}
