package com.discuss.discuss.service.notification;

import com.discuss.discuss.entity.User;
import com.discuss.discuss.repository.UserNotificationPreferenceRepository;
import com.discuss.discuss.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserNotificationPreferenceService {
    private final UserService users;
    private final UserNotificationPreferenceRepository preferences;

    @Transactional(readOnly = true)
    public boolean isNewFollowerEnabled() {
        return preferences.findById(users.getCurrentUser().getId())
                .map(preference -> preference.isNewFollowerEnabled())
                .orElse(true);
    }

    @Transactional
    public boolean updateNewFollowerEnabled(boolean enabled) {
        User user = users.getCurrentUser();
        preferences.saveNewFollowerPreference(user.getId(), enabled, LocalDateTime.now());
        return enabled;
    }
}
