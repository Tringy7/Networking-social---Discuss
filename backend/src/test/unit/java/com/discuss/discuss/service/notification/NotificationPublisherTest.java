package com.discuss.discuss.service.notification;

import com.discuss.discuss.entity.Community;
import com.discuss.discuss.entity.Post;
import com.discuss.discuss.enums.CommunityStatus;
import com.discuss.discuss.enums.CommunityVisibility;
import com.discuss.discuss.enums.PostStatus;
import com.discuss.discuss.repository.CommunityMemberRepository;
import com.discuss.discuss.repository.CommunityRepository;
import com.discuss.discuss.repository.PostRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class NotificationPublisherTest {
    private final JwtDecoder decoder = mock(JwtDecoder.class);
    private final CommunityRepository communities = mock(CommunityRepository.class);
    private final CommunityMemberRepository memberships = mock(CommunityMemberRepository.class);
    private final PostRepository posts = mock(PostRepository.class);
    private final NotificationPublisher publisher = new NotificationPublisher(decoder, JsonMapper.builder().build(),
            communities, memberships, posts);

    @Test
    void sendsOnlyToRegisteredSessionsOfTheRecipient() throws Exception {
        WebSocketSession first = connect("first", 7);
        WebSocketSession second = connect("second", 7);
        WebSocketSession other = connect("other", 8);

        publisher.onNotificationChanged(new NotificationPublisher.Changed(7, 42L));

        TextMessage created = new TextMessage("{\"type\":\"notification.created\",\"notificationId\":\"42\"}");
        verify(first).sendMessage(created);
        verify(second).sendMessage(created);
        verifyNoInteractions(other);

        publisher.afterConnectionClosed(first, CloseStatus.NORMAL);
        publisher.onNotificationChanged(new NotificationPublisher.Changed(7, null));

        TextMessage changed = new TextMessage("{\"type\":\"notification.changed\"}");
        verify(first, never()).sendMessage(changed);
        verify(second).sendMessage(changed);
    }

    @Test
    void deliversNewCommunityPostsToSubscribedHomeFeeds() throws Exception {
        WebSocketSession session = connect("feed", 7);
        Community community = Community.builder().name("java").status(CommunityStatus.ACTIVE)
                .visibility(CommunityVisibility.PUBLIC).build();
        when(communities.findByName("java")).thenReturn(Optional.of(community));

        publisher.handleTextMessage(session, new TextMessage("{\"type\":\"feed.subscribe\"}"));
        publisher.onCommunityPostCreated(new NotificationEvents.CommunityPostCreated("java", 42L));

        var messages = org.mockito.ArgumentCaptor.forClass(TextMessage.class);
        verify(session).sendMessage(messages.capture());
        assertThat(messages.getAllValues()).anySatisfy(message -> {
            assertThat(message.getPayload()).contains("\"type\":\"post.created\"")
                    .contains("\"communityName\":\"java\"").contains("\"postId\":42");
        });
    }

    @Test
    void deniesSubscriptionToPrivateCommunitiesAndDoesNotDeliverTheirPosts() throws Exception {
        WebSocketSession session = connect("private", 7);
        Community community = Community.builder().name("secret").status(CommunityStatus.ACTIVE)
                .visibility(CommunityVisibility.PRIVATE).build();
        when(communities.findByName("secret")).thenReturn(Optional.of(community));
        when(memberships.existsByCommunity_IdAndUser_IdAndStatus(any(), any(), any())).thenReturn(false);

        publisher.handleTextMessage(session,
                new TextMessage("{\"type\":\"community.subscribe\",\"communityName\":\"secret\"}"));
        publisher.onCommunityPostCreated(new NotificationEvents.CommunityPostCreated("secret", 43L));

        var message = org.mockito.ArgumentCaptor.forClass(TextMessage.class);
        verify(session).sendMessage(message.capture());
        assertThat(message.getValue().getPayload()).contains("community.subscription.denied");
        verify(memberships).existsByCommunity_IdAndUser_IdAndStatus(any(), any(), any());
    }

    @Test
    void deliversPostAndCommentRealtimeEventsToPostSubscribersIncludingGuestsForPublicPosts() throws Exception {
        WebSocketSession guest = connectGuest("guest-1");
        Community community = Community.builder().name("java").status(CommunityStatus.ACTIVE)
                .visibility(CommunityVisibility.PUBLIC).build();
        Post post = Post.builder().id(99L).community(community).status(PostStatus.PUBLISHED).build();
        when(posts.findById(99L)).thenReturn(Optional.of(post));
        when(communities.findByName("java")).thenReturn(Optional.of(community));

        publisher.handleTextMessage(guest, new TextMessage("{\"type\":\"post.subscribe\",\"postId\":\"99\"}"));
        clearInvocations(guest);

        publisher.onPostVoted(new NotificationEvents.PostVoted(99L, "java", 15L));
        publisher.onCommentVoted(new NotificationEvents.CommentVoted(99L, "java", 501L, 7L));

        var messages = org.mockito.ArgumentCaptor.forClass(TextMessage.class);
        verify(guest, times(2)).sendMessage(messages.capture());
        assertThat(messages.getAllValues().get(0).getPayload())
                .contains("\"type\":\"post.voted\"").contains("\"postId\":\"99\"").contains("\"voteScore\":15");
        assertThat(messages.getAllValues().get(1).getPayload())
                .contains("\"type\":\"comment.voted\"").contains("\"commentId\":\"501\"").contains("\"voteScore\":7");
    }

    @Test
    void deniesGuestPostSubscriptionForPrivateCommunities() throws Exception {
        WebSocketSession guest = connectGuest("guest-private");
        Community community = Community.builder().name("secret").status(CommunityStatus.ACTIVE)
                .visibility(CommunityVisibility.PRIVATE).build();
        Post post = Post.builder().id(100L).community(community).status(PostStatus.PUBLISHED).build();
        when(posts.findById(100L)).thenReturn(Optional.of(post));

        publisher.handleTextMessage(guest, new TextMessage("{\"type\":\"post.subscribe\",\"postId\":\"100\"}"));

        var message = org.mockito.ArgumentCaptor.forClass(TextMessage.class);
        verify(guest).sendMessage(message.capture());
        assertThat(message.getValue().getPayload()).contains("post.subscription.denied");
    }

    private WebSocketSession connectGuest(String id) throws Exception {
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn(id);
        when(session.getAttributes()).thenReturn(Map.of(NotificationPublisher.GUEST, Boolean.TRUE));
        publisher.afterConnectionEstablished(session);
        verify(session).sendMessage(new TextMessage("{\"type\":\"ready\"}"));
        clearInvocations(session);
        return session;
    }

    private WebSocketSession connect(String id, long userId) throws Exception {
        WebSocketSession session = mock(WebSocketSession.class);
        Jwt jwt = Jwt.withTokenValue(id).header("alg", "HS256").subject(Long.toString(userId))
                .expiresAt(Instant.now().plusSeconds(60)).build();
        when(session.getId()).thenReturn(id);
        when(session.getAttributes()).thenReturn(Map.of(NotificationPublisher.IDENTITY,
                new NotificationPublisher.Identity(userId, jwt)));
        publisher.afterConnectionEstablished(session);
        verify(session).sendMessage(new TextMessage("{\"type\":\"ready\"}"));
        clearInvocations(session);
        return session;
    }
}
