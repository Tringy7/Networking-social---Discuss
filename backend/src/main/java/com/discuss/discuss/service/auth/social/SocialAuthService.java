package com.discuss.discuss.service.auth.social;

import com.discuss.discuss.dto.auth.AuthResult;
import com.discuss.discuss.dto.auth.SocialUserInfo;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.Provider;
import com.discuss.discuss.enums.UserRole;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.exception.auth.AuthErrorCode;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.service.auth.TokenService;
import com.discuss.discuss.service.user.UserProfileService;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SocialAuthService {

    private final SocialAuthProviderFactory socialAuthProviderFactory;
    private final UserRepository userRepository;
    private final UserProfileService userProfileService;
    private final TokenService tokenService;

    @Transactional
    public AuthResult loginWithProvider(String providerName, String token) {
        SocialAuthProvider provider = socialAuthProviderFactory.getProvider(providerName);
        SocialUserInfo socialUser = provider.verifyToken(token);

        if (!socialUser.isEmailVerified()) {
            throw new AuthException(AuthErrorCode.UNSUPPORTED_PROVIDER,"Email not verified by " + providerName);
        }

        String normalizedEmail = socialUser.getEmail().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByGoogleEmail(normalizedEmail).orElse(null);
        if (user == null) {
            User existingByPrimaryEmail = userRepository.findByEmail(normalizedEmail).orElse(null);
            if (existingByPrimaryEmail != null) {
                // Migrate accounts created by the previous Google-only flow.
                if (existingByPrimaryEmail.getProvider() == Provider.GOOGLE
                        && existingByPrimaryEmail.getGoogleEmail() == null) {
                    existingByPrimaryEmail.setGoogleEmail(normalizedEmail);
                    user = existingByPrimaryEmail;
                } else {
                    throw new AuthException(AuthErrorCode.GOOGLE_ACCOUNT_NOT_LINKED);
                }
            } else {
                user = createSocialUser(normalizedEmail, socialUser.getName(), providerName);
            }
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AuthException(AuthErrorCode.ACCOUNT_LOCKED);
        }

        if (user.getStatus() == UserStatus.ACTIVE && user.getProvider() == Provider.GOOGLE
                && user.getUsername().equalsIgnoreCase(normalizedEmail)) {
            user.setUsername(generateUsername(normalizedEmail));
            userRepository.saveAndFlush(user);
        }
        return tokenService.issueTokens(user);
    }

    @Transactional
    public SocialUserInfo verifyGoogleCredential(String idToken) {
        SocialUserInfo googleUser = socialAuthProviderFactory.getProvider("google").verifyToken(idToken);
        if (!googleUser.isEmailVerified()) {
            throw new AuthException(AuthErrorCode.SOCIAL_VERIFICATION_FAILED);
        }
        return googleUser;
    }

    @Transactional
    public User handleUserHasStatusPending(User user, String displayName) {
        user.setPassword(null);
        user.setStatus(UserStatus.ACTIVE);
        user.setProvider(Provider.GOOGLE);

        userRepository.save(user);
        userProfileService.upsertDisplayName(user, displayName);
        return user;
    }

    private String generateUsername(String email) {
        String base = email.substring(0, email.indexOf('@')).replaceAll("[^a-z0-9_]", "_");
        if (base.length() < 3) base = "user_" + base;
        if (base.length() > 30) base = base.substring(0, 30);
        String candidate = base;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base.substring(0, Math.min(base.length(), 21)) + "_"
                    + UUID.randomUUID().toString().substring(0, 8);
        }
        return candidate;
    }

    private User createSocialUser(String email, String displayName, String providerName) {
        User newUser = User.builder()
                .email(email)
                .googleEmail(email)
                .username(generateUsername(email))
                .password(null)
                .role(UserRole.USER)
                .status(UserStatus.ACTIVE)
                .provider(Provider.valueOf(providerName.toUpperCase()))
                .build();

        User savedUser = userRepository.save(newUser);
        userProfileService.upsertDisplayName(savedUser, displayName);
        return savedUser;
    }
}
