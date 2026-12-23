package com.discuss.discuss.controller.auth;

import com.discuss.discuss.dto.auth.AuthSessionResponse;
import com.discuss.discuss.dto.common.ApiResponse;
import com.discuss.discuss.service.auth.TokenService;
import com.discuss.discuss.service.notification.NotificationPublisher;
import com.discuss.discuss.utils.CookieUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Listing and revocation of the current user's login sessions. */
@RestController
@RequestMapping("/auth/sessions")
@RequiredArgsConstructor
public class AuthSessionController {

    private final TokenService tokenService;
    private final CookieUtil cookieUtil;
    private final NotificationPublisher notificationPublisher;

    @GetMapping
    public ResponseEntity<List<AuthSessionResponse>> sessions() {
        return ResponseEntity.ok(tokenService.listSessions());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> revokeSession(@PathVariable String id) {
        boolean current = tokenService.revokeSession(id);
        notificationPublisher.revokeSession(id);
        return ResponseEntity.ok()
                .headers(current ? cookieUtil.buildClearedAuthHeaders() : new HttpHeaders())
                .body(new ApiResponse("Session revoked successfully"));
    }
}
