package com.discuss.discuss.controller.notification;

import com.discuss.discuss.service.notification.UserNotificationPreferenceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users/me/settings/notifications/follow")
@RequiredArgsConstructor
public class UserNotificationPreferenceController {
    private final UserNotificationPreferenceService preferences;

    public record PreferenceRequest(@NotNull Boolean enabled) {}
    public record PreferenceResponse(boolean enabled) {}

    @GetMapping
    public ResponseEntity<PreferenceResponse> getPreference() {
        return ResponseEntity.ok(new PreferenceResponse(preferences.isNewFollowerEnabled()));
    }

    @PutMapping
    public ResponseEntity<PreferenceResponse> updatePreference(@Valid @RequestBody PreferenceRequest request) {
        return ResponseEntity.ok(new PreferenceResponse(preferences.updateNewFollowerEnabled(request.enabled())));
    }
}
