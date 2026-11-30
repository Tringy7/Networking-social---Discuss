package com.discuss.discuss.service.chat;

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
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatUpdates extends TextWebSocketHandler {
    public static final String IDENTITY = ChatUpdates.class.getName() + ".identity";
    public record Identity(long userId, Jwt token) {}
    public record Changed(Set<Long> recipients, long conversationId, String event) {
        public Changed(Set<Long> recipients, long conversationId) {
            this(recipients, conversationId, "chat");
        }
    }
    private record Subscription(WebSocketSession socket, Jwt token) {}
    private final ConcurrentHashMap<Long, Set<Subscription>> subscriptions = new ConcurrentHashMap<>();
    private final JwtDecoder decoder;

    public ChatUpdates(@Qualifier("jwtDecoder") JwtDecoder decoder) {
        this.decoder = decoder;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        if (!(session.getAttributes().get(IDENTITY) instanceof Identity identity) || !valid(identity.token())) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        long userId = identity.userId();
        var subscription = new Subscription(new ConcurrentWebSocketSessionDecorator(session, 5000, 16384), identity.token());
        var clients = subscriptions.compute(userId, (id, current) -> {
            var active = current == null ? ConcurrentHashMap.<Subscription>newKeySet() : current;
            if (active.size() < 12) active.add(subscription);
            return active;
        });
        if (!clients.contains(subscription)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        write(userId, subscription, new TextMessage("{\"type\":\"ready\",\"conversationId\":0}"));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        if (session.getAttributes().get(IDENTITY) instanceof Identity identity) {
            subscriptions.computeIfPresent(identity.userId(), (id, clients) -> {
                clients.removeIf(client -> client.socket().getId().equals(session.getId()));
                return clients.isEmpty() ? null : clients;
            });
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable error) throws IOException {
        afterConnectionClosed(session, CloseStatus.SERVER_ERROR);
        session.close(CloseStatus.SERVER_ERROR);
    }

    @Async
    @TransactionalEventListener
    public void changed(Changed event) {
        event.recipients().forEach(userId -> publish(userId, event.event(), event.conversationId()));
    }

    public boolean online(long userId) {
        var clients = subscriptions.get(userId);
        return clients != null && clients.stream().anyMatch(client -> client.socket().isOpen() && valid(client.token()));
    }

    private void publish(long userId, String event, long conversationId) {
        var clients = subscriptions.get(userId);
        if (clients == null) return;
        for (var client : clients) {
            try {
                if (!valid(client.token())) throw new JwtException("Expired token");
                decoder.decode(client.token().getTokenValue());
                write(userId, client, new TextMessage("{\"type\":\"" + event + "\",\"conversationId\":" + conversationId + "}"));
            } catch (JwtException denied) {
                disconnect(userId, client, CloseStatus.POLICY_VIOLATION);
            }
        }
    }

    private static boolean valid(Jwt token) {
        return token != null && token.getExpiresAt() != null && token.getExpiresAt().isAfter(Instant.now());
    }

    private void write(long userId, Subscription client, TextMessage event) {
        try {
            client.socket().sendMessage(event);
        } catch (IOException | IllegalStateException closed) {
            disconnect(userId, client, CloseStatus.SERVER_ERROR);
        }
    }

    private void disconnect(long userId, Subscription client, CloseStatus status) {
        subscriptions.computeIfPresent(userId, (id, clients) -> {
            clients.remove(client);
            return clients.isEmpty() ? null : clients;
        });
        try {
            client.socket().close(status);
        } catch (IOException ignored) {
            // The connection is already removed.
        }
    }
}
