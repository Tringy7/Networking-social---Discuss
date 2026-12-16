package com.discuss.discuss.config;

import com.discuss.discuss.service.chat.ChatUpdates;
import com.discuss.discuss.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class ChatWebSocketConfiguration implements WebSocketConfigurer {
    private final ChatUpdates updates;
    private final UserService users;
    @org.springframework.beans.factory.annotation.Value("${app.cors.allowed-origins:" + SecurityConfiguration.FRONTEND_ORIGIN + "}")
    private String allowedOrigins;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(updates, "/chat/events")
                .setAllowedOrigins(SecurityConfiguration.parseAllowedOrigins(allowedOrigins))
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                                   WebSocketHandler handler, Map<String, Object> attributes) {
                        if (!(SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken auth)) {
                            return false;
                        }
                        attributes.put(ChatUpdates.IDENTITY,
                                new ChatUpdates.Identity(users.getCurrentUser().getId(), auth.getToken()));
                        return true;
                    }

                    @Override
                    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                               WebSocketHandler handler, Exception exception) {
                    }
                });
    }
}
