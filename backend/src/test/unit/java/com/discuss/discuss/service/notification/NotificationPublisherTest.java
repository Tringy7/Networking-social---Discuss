package com.discuss.discuss.service.notification;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.discuss.discuss.repository.CommunityMemberRepository;
import com.discuss.discuss.repository.CommunityRepository;

import java.time.Instant;
import java.util.Map;

import static org.mockito.Mockito.*;

class NotificationPublisherTest {
    private final JwtDecoder decoder = mock(JwtDecoder.class);
    private final NotificationPublisher publisher = new NotificationPublisher(decoder, new ObjectMapper(),
            mock(CommunityRepository.class), mock(CommunityMemberRepository.class));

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
