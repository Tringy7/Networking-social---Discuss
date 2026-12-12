package com.discuss.discuss.service.notification;

import com.discuss.discuss.entity.Community;
import com.discuss.discuss.enums.CommunityStatus;
import com.discuss.discuss.enums.CommunityVisibility;
import com.discuss.discuss.enums.MembershipStatus;
import com.discuss.discuss.repository.CommunityMemberRepository;
import com.discuss.discuss.repository.CommunityRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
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
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class NotificationPublisher extends TextWebSocketHandler {
    public static final String IDENTITY = NotificationPublisher.class.getName() + ".identity";

    public record Identity(long userId, Jwt token) {}
    record Changed(long recipientId, Long notificationId) {}
    private record Client(WebSocketSession session, Jwt token, Set<String> communities) {}

    private final JwtDecoder decoder;
    private final ObjectMapper json;
    private final CommunityRepository communitiesRepository;
    private final CommunityMemberRepository memberships;
    private final Map<Long, Map<String, Client>> sessions = new ConcurrentHashMap<>();

    public NotificationPublisher(@Qualifier("jwtDecoder") JwtDecoder decoder, ObjectMapper json,
                                 CommunityRepository communitiesRepository, CommunityMemberRepository memberships) {
        this.decoder = decoder;
        this.json = json;
        this.communitiesRepository = communitiesRepository;
        this.memberships = memberships;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        if (!(session.getAttributes().get(IDENTITY) instanceof Identity identity)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        Client client = new Client(new ConcurrentWebSocketSessionDecorator(session, 5000, 65536), identity.token(),
                ConcurrentHashMap.newKeySet());
        sessions.compute(identity.userId(), (id, existing) -> {
            Map<String, Client> clients = existing == null ? new ConcurrentHashMap<>() : existing;
            clients.put(session.getId(), client);
            return clients;
        });
        send(identity.userId(), client, new TextMessage("{\"type\":\"ready\"}"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        if (!(session.getAttributes().get(IDENTITY) instanceof Identity identity)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        Client client = sessions.getOrDefault(identity.userId(), Map.of()).get(session.getId());
        if (client == null) return;
        try {
            JsonNode command = json.readTree(message.getPayload());
            String type = command.path("type").asText();
            if ("feed.subscribe".equals(type)) {
                client.communities().add("__home_feed__");
                return;
            }
            if ("feed.unsubscribe".equals(type)) {
                client.communities().remove("__home_feed__");
                return;
            }
            String communityName = command.path("communityName").asText("").trim();
            if (communityName.isBlank() || communityName.length() > 64) throw new IllegalArgumentException();
            if ("community.subscribe".equals(type)) {
                if (!canViewCommunity(communityName, identity.userId())) {
                    client.communities().remove(communityName);
                    client.session().sendMessage(new TextMessage(json.writeValueAsString(Map.of(
                            "type", "community.subscription.denied", "communityName", communityName))));
                    return;
                }
                client.communities().add(communityName);
                client.session().sendMessage(new TextMessage(json.writeValueAsString(Map.of(
                        "type", "community.subscribed", "communityName", communityName))));
            } else if ("community.unsubscribe".equals(type)) {
                client.communities().remove(communityName);
            } else {
                session.close(CloseStatus.POLICY_VIOLATION);
            }
        } catch (RuntimeException malformed) {
            session.close(CloseStatus.POLICY_VIOLATION);
        }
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

    @Async
    @TransactionalEventListener
    public void onCommunityPostCreated(NotificationEvents.CommunityPostCreated event) {
        Community community = communitiesRepository.findByName(event.communityName()).orElse(null);
        if (community == null || community.getStatus() != CommunityStatus.ACTIVE) return;
        TextMessage message;
        try {
            message = new TextMessage(json.writeValueAsString(Map.of(
                    "type", "post.created", "communityName", event.communityName(), "postId", event.postId())));
        } catch (JacksonException failure) {
            log.debug("Could not serialize community post event", failure);
            return;
        }
        sessions.forEach((userId, clients) -> clients.values().forEach(client -> {
            if ((client.communities().contains(event.communityName())
                    || client.communities().contains("__home_feed__")) && canViewCommunity(community, userId)) {
                send(userId, client, message);
            }
        }));
    }

    private boolean canViewCommunity(String name, long userId) {
        return communitiesRepository.findByName(name).filter(community -> canViewCommunity(community, userId)).isPresent();
    }

    private boolean canViewCommunity(Community community, long userId) {
        if (community.getStatus() != CommunityStatus.ACTIVE) return false;
        if (community.getOwner() != null && community.getOwner().getId().equals(userId)) return true;
        if (community.getVisibility() == CommunityVisibility.PUBLIC) return true;
        return memberships.existsByCommunity_IdAndUser_IdAndStatus(
                community.getId(), userId, MembershipStatus.ACTIVE);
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
