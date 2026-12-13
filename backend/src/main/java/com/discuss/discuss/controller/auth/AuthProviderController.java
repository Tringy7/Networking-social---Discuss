package com.discuss.discuss.controller.auth;

import com.discuss.discuss.dto.auth.AuthResponseDTO;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.mapper.auth.AuthMapper;
import com.discuss.discuss.service.auth.social.GoogleAccountLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Linking external login providers to the authenticated account. */
@RestController
@RequestMapping("/auth/providers")
@RequiredArgsConstructor
public class AuthProviderController {

    private final AuthMapper authMapper;
    private final GoogleAccountLinkService googleAccountLinkService;

    public record LinkProviderRequest(@jakarta.validation.constraints.NotBlank String token) {
    }

    @PostMapping("/google/link")
    public ResponseEntity<AuthResponseDTO> linkGoogle(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody LinkProviderRequest request) {
        User user = googleAccountLinkService.link(jwt.getSubject(), request.token());
        return ResponseEntity.ok(authMapper.toResponse(user, "Google account linked successfully"));
    }

    @DeleteMapping("/google/link")
    public ResponseEntity<AuthResponseDTO> unlinkGoogle(@AuthenticationPrincipal Jwt jwt) {
        User user = googleAccountLinkService.unlink(jwt.getSubject());
        return ResponseEntity.ok(authMapper.toResponse(user, "Google account unlinked successfully"));
    }
}
