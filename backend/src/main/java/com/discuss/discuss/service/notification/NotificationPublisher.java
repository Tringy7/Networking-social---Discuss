package com.discuss.discuss.service.notification;

import com.discuss.discuss.entity.Community;
import com.discuss.discuss.entity.Post;
import com.discuss.discuss.enums.CommunityStatus;
import com.discuss.discuss.enums.CommunityVisibility;
import com.discuss.discuss.enums.MembershipStatus;
import com.discuss.discuss.enums.PostStatus;
import com.discuss.discuss.repository.CommunityMemberRepository;
import com.discuss.discuss.repository.CommunityRepository;
import com.discuss.discuss.repository.PostRepository;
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
    public static final String GUEST = NotificationPublisher.class.getName() + ".guest";
    private static final long GUEST_BUCKET = -1L;

    public record Identity(long userId, Jwt token) {}
    record Changed(long recipientId, Long notificationId) {}
    private record Client(WebSocketSession session, Long userId, Jwt token, Set<String> communities, Set<Long> posts) {}

    private final JwtDecoder decoder;
    private final ObjectMapper json;
    private final CommunityRepository communitiesRepository;
    private final CommunityMemberRepository memberships;
    private final PostRepository postRepository;
    private final Map<Long, Map<String, Client>> sessions = new ConcurrentHashMap<>();

    public NotificationPublisher(@Qualifier("jwtDecoder") JwtDecoder decoder, ObjectMapper json,
                                 CommunityRepository communitiesRepository, CommunityMemberRepository memberships,
                                 PostRepository postRepository) {
        this.decoder = decoder;
        this.json = json;
        this.communitiesRepository = communitiesRepository;
        this.memberships = memberships;
        this.postRepository = postRepository;
    }

    public void revokeSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) return;
        TextMessage payload = new TextMessage("{\"type\":\"session.revoked\"}");
        sessions.forEach((bucket, clients) -> {
            if (bucket == GUEST_BUCKET) return;
            clients.values().forEach(client -> {
                if (client.token() != null && sessionId.equals(client.token().getClaimAsString("sid"))) {
                    send(bucket, client, payload);
                    try {
                        client.session().close(CloseStatus.POLICY_VIOLATION);
                    } catch (IOException ignored) {
                    }
                }
            });
        });
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        Long userId;
        Jwt token;
        if (session.getAttributes().get(IDENTITY) instanceof Identity identity) {
            userId = identity.userId();
            token = identity.token();
        } else if (Boolean.TRUE.equals(session.getAttributes().get(GUEST))) {
            userId = null;
            token = null;
        } else {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        long bucket = userId == null ? GUEST_BUCKET : userId;
        Client client = new Client(new ConcurrentWebSocketSessionDecorator(session, 5000, 65536), userId, token,
                ConcurrentHashMap.newKeySet(), ConcurrentHashMap.newKeySet());
        sessions.compute(bucket, (id, existing) -> {
            Map<String, Client> clients = existing == null ? new ConcurrentHashMap<>() : existing;
            clients.put(session.getId(), client);
            return clients;
        });
        send(bucket, client, new TextMessage("{\"type\":\"ready\"}"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        long bucket;
        if (session.getAttributes().get(IDENTITY) instanceof Identity identity) {
            bucket = identity.userId();
        } else if (Boolean.TRUE.equals(session.getAttributes().get(GUEST))) {
            bucket = GUEST_BUCKET;
        } else {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        Client client = sessions.getOrDefault(bucket, Map.of()).get(session.getId());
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
            if ("post.subscribe".equals(type)) {
                Long postId = parsePostId(command.path("postId"));
                if (postId == null) throw new IllegalArgumentException();
                if (!canViewPost(postId, client.userId())) {
                    client.posts().remove(postId);
                    send(bucket, client, new TextMessage(json.writeValueAsString(Map.of(
                            "type", "post.subscription.denied", "postId", String.valueOf(postId)))));
                    return;
                }
                client.posts().add(postId);
                send(bucket, client, new TextMessage(json.writeValueAsString(Map.of(
                        "type", "post.subscribed", "postId", String.valueOf(postId)))));
                return;
            }
            if ("post.unsubscribe".equals(type)) {
                Long postId = parsePostId(command.path("postId"));
                if (postId == null) throw new IllegalArgumentException();
                client.posts().remove(postId);
                return;
            }
            String communityName = command.path("communityName").asText("").trim();
            if (communityName.isBlank() || communityName.length() > 64) throw new IllegalArgumentException();
            if ("community.subscribe".equals(type)) {
                if (!canViewCommunity(communityName, client.userId())) {
                    client.communities().remove(communityName);
                    send(bucket, client, new TextMessage(json.writeValueAsString(Map.of(
                            "type", "community.subscription.denied", "communityName", communityName))));
                    return;
                }
                client.communities().add(communityName);
                send(bucket, client, new TextMessage(json.writeValueAsString(Map.of(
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
        } else if (Boolean.TRUE.equals(session.getAttributes().get(GUEST))) {
            remove(GUEST_BUCKET, session.getId());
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
        broadcastToCommunityAndFeed(event.communityName(), null, Map.of(
                "type", "post.created",
                "communityName", event.communityName(),
                "postId", event.postId()));
    }

    @Async
    @TransactionalEventListener
    public void onPostVoted(NotificationEvents.PostVoted event) {
        broadcastToPostAndFeeds(event.communityName(), event.postId(), Map.of(
                "type", "post.voted",
                "postId", String.valueOf(event.postId()),
                "communityName", event.communityName(),
                "voteScore", event.voteScore()));
    }

    @Async
    @TransactionalEventListener
    public void onPostUpdated(NotificationEvents.PostUpdated event) {
        broadcastToPostAndFeeds(event.communityName(), event.postId(), Map.of(
                "type", "post.updated",
                "postId", String.valueOf(event.postId()),
                "communityName", event.communityName(),
                "post", event.post()));
    }

    @Async
    @TransactionalEventListener
    public void onPostPinned(NotificationEvents.PostPinned event) {
        broadcastToPostAndFeeds(event.communityName(), event.postId(), Map.of(
                "type", "post.pinned",
                "postId", String.valueOf(event.postId()),
                "communityName", event.communityName(),
                "pinned", event.pinned()));
    }

    @Async
    @TransactionalEventListener
    public void onPostDeleted(NotificationEvents.PostDeleted event) {
        broadcastToPostAndFeeds(event.communityName(), event.postId(), Map.of(
                "type", "post.deleted",
                "postId", String.valueOf(event.postId()),
                "communityName", event.communityName()));
    }

    @Async
    @TransactionalEventListener
    public void onPostRestored(NotificationEvents.PostRestored event) {
        broadcastToPostAndFeeds(event.communityName(), event.postId(), Map.of(
                "type", "post.restored",
                "postId", String.valueOf(event.postId()),
                "communityName", event.communityName(),
                "post", event.post()));
    }

    @Async
    @TransactionalEventListener
    public void onCommentUpserted(NotificationEvents.CommentUpserted event) {
        broadcastToPostAndFeeds(event.communityName(), event.postId(), Map.of(
                "type", event.eventType(),
                "postId", String.valueOf(event.postId()),
                "communityName", event.communityName(),
                "commentCount", event.commentCount(),
                "comment", event.comment()));
    }

    @Async
    @TransactionalEventListener
    public void onCommentVoted(NotificationEvents.CommentVoted event) {
        broadcastToPostOnly(event.communityName(), event.postId(), Map.of(
                "type", "comment.voted",
                "postId", String.valueOf(event.postId()),
                "communityName", event.communityName(),
                "commentId", String.valueOf(event.commentId()),
                "voteScore", event.voteScore()));
    }

    @Async
    @TransactionalEventListener
    public void onCommentDeleted(NotificationEvents.CommentDeleted event) {
        broadcastToPostAndFeeds(event.communityName(), event.postId(), Map.of(
                "type", "comment.deleted",
                "postId", String.valueOf(event.postId()),
                "communityName", event.communityName(),
                "commentId", String.valueOf(event.commentId()),
                "commentCount", event.commentCount()));
    }

    private void broadcastToCommunityAndFeed(String communityName, Long postId, Map<String, Object> payload) {
        broadcast(communityName, postId, payload, true);
    }

    private void broadcastToPostAndFeeds(String communityName, Long postId, Map<String, Object> payload) {
        broadcast(communityName, postId, payload, true);
    }

    private void broadcastToPostOnly(String communityName, Long postId, Map<String, Object> payload) {
        broadcast(communityName, postId, payload, false);
    }

    private void broadcast(String communityName, Long postId, Map<String, Object> payload, boolean includeFeeds) {
        Community community = communitiesRepository.findByName(communityName).orElse(null);
        if (community == null || community.getStatus() != CommunityStatus.ACTIVE) return;
        TextMessage message;
        try {
            message = new TextMessage(json.writeValueAsString(payload));
        } catch (JacksonException failure) {
            log.debug("Could not serialize realtime event", failure);
            return;
        }
        sessions.forEach((bucket, clients) -> clients.values().forEach(client -> {
            boolean subscribedToPost = postId != null && client.posts().contains(postId);
            boolean subscribedToFeed = includeFeeds && (client.communities().contains(communityName)
                    || client.communities().contains("__home_feed__"));
            if ((subscribedToPost || subscribedToFeed) && canViewCommunity(community, client.userId())) {
                send(bucket, client, message);
            }
        }));
    }

    private Long parsePostId(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) return null;
        if (node.isIntegralNumber()) return node.asLong();
        String text = node.asText("").trim();
        if (text.isEmpty() || text.length() > 32) return null;
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private boolean canViewPost(Long postId, Long userId) {
        Post post = postRepository.findById(postId).orElse(null);
        if (post == null || post.getStatus() != PostStatus.PUBLISHED) return false;
        return canViewCommunity(post.getCommunity(), userId);
    }

    private boolean canViewCommunity(String name, Long userId) {
        return communitiesRepository.findByName(name).filter(community -> canViewCommunity(community, userId)).isPresent();
    }

    private boolean canViewCommunity(Community community, Long userId) {
        if (community == null || community.getStatus() != CommunityStatus.ACTIVE) return false;
        if (userId != null && community.getOwner() != null && community.getOwner().getId().equals(userId)) return true;
        if (community.getVisibility() == CommunityVisibility.PUBLIC) return true;
        if (userId == null) return false;
        return memberships.existsByCommunity_IdAndUser_IdAndStatus(
                community.getId(), userId, MembershipStatus.ACTIVE);
    }

    private void send(long bucket, Client client, TextMessage message) {
        CloseStatus status;
        try {
            if (client.token() != null) {
                Instant expiresAt = client.token().getExpiresAt();
                if (expiresAt == null || !expiresAt.isAfter(Instant.now())) {
                    throw new JwtException("Expired token");
                }
                decoder.decode(client.token().getTokenValue());
            }
            client.session().sendMessage(message);
            return;
        } catch (JwtException denied) {
            status = CloseStatus.POLICY_VIOLATION;
        } catch (IOException | RuntimeException failure) {
            log.debug("Notification WebSocket delivery failed", failure);
            status = CloseStatus.SERVER_ERROR;
        }
        remove(bucket, client.session().getId());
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
