package com.discuss.discuss.service.auth.social;

import com.discuss.discuss.dto.auth.SocialUserInfo;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.Provider;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.exception.auth.AuthErrorCode;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class GoogleAccountLinkService {

    private final SocialAuthService socialAuthService;
    private final UserRepository users;

    @Transactional
    public User link(String username, String googleIdToken) {
        User currentUser = activeUser(username);
        if (currentUser.getGoogleEmail() != null) {
            throw new AuthException(AuthErrorCode.ACCOUNT_ALREADY_EXISTS, "A Google account is already linked");
        }

        SocialUserInfo google = socialAuthService.verifyGoogleCredential(googleIdToken);
        String googleEmail = normalize(google.getEmail());
        ensureEmailAvailable(googleEmail, currentUser);

        // The verified ID token proves control of this Google account, so an email OTP is unnecessary.
        currentUser.setGoogleEmail(googleEmail);
        User saved = users.save(currentUser);
        return saved;
    }

    @Transactional
    public User unlink(String username) {
        User currentUser = activeUser(username);
        if (currentUser.getGoogleEmail() == null || currentUser.getGoogleEmail().isBlank()) {
            throw new AuthException(AuthErrorCode.GOOGLE_ACCOUNT_NOT_LINKED, "No Google account is linked");
        }
        if (currentUser.getProvider() == Provider.GOOGLE
                && (currentUser.getPassword() == null || currentUser.getPassword().isBlank())) {
            throw new AuthException(AuthErrorCode.GOOGLE_LINK_REQUIRED_FOR_LOGIN);
        }

        currentUser.setGoogleEmail(null);
        return users.save(currentUser);
    }

    private User activeUser(String username) {
        User user = users.findByUsername(username)
                .orElseThrow(() -> new AuthException(AuthErrorCode.USER_NOT_FOUND));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AuthException(AuthErrorCode.ACCOUNT_LOCKED);
        }
        return user;
    }

    private void ensureEmailAvailable(String email, User currentUser) {
        users.findByEmail(email).filter(user -> !user.getId().equals(currentUser.getId()))
                .ifPresent(user -> { throw new AuthException(AuthErrorCode.ACCOUNT_ALREADY_EXISTS); });
        users.findByGoogleEmail(email).filter(user -> !user.getId().equals(currentUser.getId()))
                .ifPresent(user -> { throw new AuthException(AuthErrorCode.ACCOUNT_ALREADY_EXISTS); });
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
