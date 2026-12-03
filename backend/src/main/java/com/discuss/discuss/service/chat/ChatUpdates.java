package com.discuss.discuss.service.chat;

import com.discuss.discuss.dto.chat.ChatMessageResponseDTO;
import com.discuss.discuss.dto.chat.SendChatMessageRequestDTO;
import com.discuss.discuss.exception.chat.ChatException;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatUpdates extends TextWebSocketHandler {
    public static final String IDENTITY = ChatUpdates.class.getName() + ".identity";

    public record Identity(long userId, Jwt token) {
    }

    public record Changed(Set<Long> recipients, long conversationId, String event) {
        public Changed(Set<Long> recipients, long conversationId) {
            this(recipients, conversationId, "chat");
        }
    }

    private record Subscription(WebSocketSession socket, Jwt token) {
    }

    private record SendCommand(String type, long conversationId, SendChatMessageRequestDTO message) {
    }

    private record SendResult(String type, long conversationId, Long clientId,
                              ChatMessageResponseDTO message, String error) {
    }

    private final ConcurrentHashMap<Long, Set<Subscription>> subscriptions = new ConcurrentHashMap<>();
    private final JwtDecoder decoder;
    private final ChatMessageService messages;
    private final ObjectMapper json;
    private final Validator validator;

    public ChatUpdates(@Qualifier("jwtDecoder") JwtDecoder decoder, ChatMessageService messages,
                       ObjectMapper json, Validator validator) {
        this.decoder = decoder;
        this.messages = messages;
        this.json = json;
        this.validator = validator;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        if (!(session.getAttributes().get(IDENTITY) instanceof Identity identity) || !isTokenUnexpired(identity.token())) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        long userId = identity.userId();
        session.setTextMessageSizeLimit(32768);
        Subscription subscription = new Subscription(
                new ConcurrentWebSocketSessionDecorator(session, 5000, 65536), identity.token());
        Set<Subscription> clients = subscriptions.compute(userId, (id, current) -> {
            Set<Subscription> active = current == null ? ConcurrentHashMap.<Subscription>newKeySet() : current;
            if (active.size() < 12) {
                active.add(subscription);
            }
            return active;
        });
        if (!clients.contains(subscription)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        sendSocketFrame(userId, subscription, new TextMessage("{\"type\":\"ready\",\"conversationId\":0}"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage frame) throws IOException {
        if (!(session.getAttributes().get(IDENTITY) instanceof Identity identity)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        long userId = identity.userId();
        Set<Subscription> clients = subscriptions.getOrDefault(userId, Set.of());
        Subscription client = clients.stream().filter(item -> item.socket().getId().equals(session.getId()))
                .findFirst().orElse(null);
        if (client == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        Jwt token;
        try {
            if (!isTokenUnexpired(identity.token())) throw new JwtException("Expired token");
            token = decoder.decode(identity.token().getTokenValue());
        } catch (JwtException denied) {
            disconnect(userId, client, CloseStatus.POLICY_VIOLATION);
            return;
        }

        SendCommand command;
        try {
            command = json.readValue(frame.getPayload(), SendCommand.class);
        } catch (JacksonException invalid) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        if (command == null || !Objects.equals(command.type(), "chat.send") || command.message() == null) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        SendChatMessageRequestDTO request = command.message();
        if (command.conversationId() <= 0 || !validator.validate(request).isEmpty()) {
            sendMessageResult(userId, client, command, null, "Invalid chat message");
            return;
        }

        SecurityContext previous = SecurityContextHolder.getContext();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new JwtAuthenticationToken(token));
        SecurityContextHolder.setContext(context);
        try {
            ChatMessageResponseDTO saved = messages.sendMessage(command.conversationId(), request.getText(),
                    request.getClientId(), request.getReplyToId(), List.of());
            sendMessageResult(userId, client, command, saved, null);
        } catch (ChatException rejected) {
            sendMessageResult(userId, client, command, null, rejected.getMessage());
        } finally {
            SecurityContextHolder.setContext(previous);
        }
    }

    private void sendMessageResult(long userId, Subscription client, SendCommand command,
                                   ChatMessageResponseDTO saved, String error) {
        SendResult result = new SendResult("chat.send.result", command.conversationId(),
                command.message().getClientId(), saved, error);
        sendSocketFrame(userId, client, new TextMessage(json.writeValueAsString(result)));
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
    public void onChatChanged(Changed event) {
        event.recipients().forEach(userId -> publishEventToUser(userId, event.event(), event.conversationId()));
    }

    public boolean isUserOnline(long userId) {
        Set<Subscription> clients = subscriptions.get(userId);
        return clients != null && clients.stream()
                .anyMatch(client -> client.socket().isOpen() && isTokenUnexpired(client.token()));
    }

    private void publishEventToUser(long userId, String event, long conversationId) {
        Set<Subscription> clients = subscriptions.get(userId);
        if (clients == null) {
            return;
        }
        for (Subscription client : clients) {
            try {
                if (!isTokenUnexpired(client.token())) throw new JwtException("Expired token");
                decoder.decode(client.token().getTokenValue());
                sendSocketFrame(userId, client, new TextMessage("{\"type\":\"" + event + "\",\"conversationId\":" + conversationId + "}"));
            } catch (JwtException denied) {
                disconnect(userId, client, CloseStatus.POLICY_VIOLATION);
            }
        }
    }

    private static boolean isTokenUnexpired(Jwt token) {
        return token != null && token.getExpiresAt() != null && token.getExpiresAt().isAfter(Instant.now());
    }

    private void sendSocketFrame(long userId, Subscription client, TextMessage event) {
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
