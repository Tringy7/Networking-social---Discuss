package com.discuss.discuss.config;

import com.discuss.discuss.service.notification.NotificationPublisher;
import com.discuss.discuss.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class NotificationWebSocketConfiguration implements WebSocketConfigurer {
    private final NotificationPublisher publisher;
    @org.springframework.beans.factory.annotation.Value("${app.cors.allowed-origins:" + SecurityConfiguration.FRONTEND_ORIGIN + "}")
    private String allowedOrigins;
    private final UserService users;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(publisher, "/notifications/events")
                .setAllowedOrigins(SecurityConfiguration.parseAllowedOrigins(allowedOrigins))
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                                   WebSocketHandler handler, Map<String, Object> attributes) {
                        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken auth
                                && auth.isAuthenticated()) {
                            attributes.put(NotificationPublisher.IDENTITY,
                                    new NotificationPublisher.Identity(users.getCurrentUser().getId(), auth.getToken()));
                        } else {
                            attributes.put(NotificationPublisher.GUEST, Boolean.TRUE);
                        }
                        return true;
                    }

                    @Override
                    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                               WebSocketHandler handler, Exception exception) {
                    }
                });
    }
}
