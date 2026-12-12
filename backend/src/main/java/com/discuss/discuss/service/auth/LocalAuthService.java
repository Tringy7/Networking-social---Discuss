package com.discuss.discuss.service.auth;

import com.discuss.discuss.dto.auth.AuthResult;
import com.discuss.discuss.dto.auth.AuthResponseDTO;
import com.discuss.discuss.dto.auth.LoginRequestDTO;
import com.discuss.discuss.dto.auth.RegisterRequestDTO;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.OtpPurpose;
import com.discuss.discuss.enums.Provider;
import com.discuss.discuss.enums.UserRole;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.exception.auth.AuthErrorCode;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.mapper.auth.AuthMapper;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.service.auth.email.EmailVerificationService;
import com.discuss.discuss.service.auth.email.OtpService;
import com.discuss.discuss.service.auth.email.PasswordResetTokenService;
import com.discuss.discuss.service.user.UserProfileService;
import com.discuss.discuss.service.user.UserPrivacyService;
import com.discuss.discuss.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LocalAuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    private final AuthMapper authMapper;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;

    private final UserService userService;
    private final UserProfileService userProfileService;
    private final UserPrivacyService userPrivacyService;
    private final TokenService tokenService;
    private final PasswordResetTokenService passwordResetTokenService;
    private final OtpService otpService;

    /*
        Register new user local
     */
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {

        String normalizedEmail = normalize(request.getEmail());

        User user = userRepository.findByEmail(normalizedEmail)
                .map(existingUser -> handleExistingUser(existingUser, request))
                .orElseGet(() -> createPendingUser(request, normalizedEmail));

        userProfileService.upsertDisplayName(user, normalizeDisplayName(
                request.getDisplayName(),
                user.getUsername()
        ));

        String message = emailVerificationService.generateAndSendOtp(
                OtpPurpose.VERIFY_EMAIL,
                user.getEmail(),
                user.getUsername()
        );

        return authMapper.toResponse(user, message);
    }

    public void resendOtp(String email) {
        emailVerificationService.resendCode(normalize(email));
    }

    @Transactional
    public void verifyEmailAndIssueTokens(
            String email,
            String code
    ) {

        String normalizedEmail = normalize(email);

        emailVerificationService.verifyCode(
                normalizedEmail,
                code
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new AuthException(AuthErrorCode.USER_NOT_FOUND)
                );

        user.setStatus(UserStatus.ACTIVE);

        userProfileService.createProfileIfAbsent(user, user.getUsername());
        userPrivacyService.createDefaultPrivacy(user);
    }

    @Transactional
    public AuthResult login(LoginRequestDTO loginRequestDTO) {
        try {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDTO.getUsername(),
                            loginRequestDTO.getPassword()
                    );

            Authentication authentication =
                    authenticationManagerBuilder
                            .getObject()
                            .authenticate(authenticationToken);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            User user = userRepository
                    .findByUsername(authentication.getName().trim())
                    .orElseThrow(() ->
                            new AuthException(AuthErrorCode.INVALID_CREDENTIALS)
                    );

            this.validateAccountStatus(user);

            return tokenService.issueTokens(user);

        } catch (BadCredentialsException ex) {
            throw new AuthException(AuthErrorCode.INVALID_CREDENTIALS);
        }
    }

    @Transactional
    public String forgotPassword(String email) {
        String normalizedEmail = normalize(email);

        User user = this.checkEmailValid(normalizedEmail);

        if (user.getProvider() != Provider.LOCAL) {
            throw new AuthException(AuthErrorCode.PASSWORD_RESET_NOT_SUPPORTED);
        }

        return emailVerificationService.generateAndSendOtp(
                OtpPurpose.FORGOT_PASSWORD,
                user.getEmail(),
                user.getUsername()
        );
    }

    @Transactional
    public String verifyForgotPassword(String email, String code) {
        String normalizedEmail = normalize(email);

        emailVerificationService.verifyCodeForForgotPassword(
                normalizedEmail,
                code
        );

        return passwordResetTokenService.generateToken(normalizedEmail);
    }

    @Transactional
    public void resetPassword(String resetToken, String newPassword) {

        String email = passwordResetTokenService.getEmailByToken(resetToken);

        User user = userRepository.findByEmail(email)
                .filter(existingUser ->
                        existingUser.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() ->
                        new AuthException(AuthErrorCode.USER_NOT_FOUND)
                );

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new AuthException(AuthErrorCode.PASSWORD_UNCHANGED);
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);
        tokenService.revokeAllUserTokens(user);

        passwordResetTokenService.consumeToken(resetToken);
    }

    public String requestChangePasswordOtp() {
        User user = getPasswordChangeUser();
        return emailVerificationService.generateAndSendOtp(
                OtpPurpose.CHANGE_PASSWORD, user.getEmail(), user.getUsername());
    }

    public String verifyChangePasswordOtp(String code) {
        User user = getPasswordChangeUser();
        if (!otpService.verifyOtp(OtpPurpose.CHANGE_PASSWORD, normalize(user.getEmail()), code)) {
            throw new AuthException(AuthErrorCode.INVALID_VERIFICATION_CODE);
        }
        // A distinct subject prevents recovery tokens being used to change a logged-in account.
        return passwordResetTokenService.generateToken(changePasswordSubject(user));
    }

    @Transactional
    public void changePassword(String verificationToken, String newPassword) {
        User user = getPasswordChangeUser();
        if (!changePasswordSubject(user).equals(passwordResetTokenService.getEmailByToken(verificationToken))) {
            throw new AuthException(AuthErrorCode.INVALID_RESET_TOKEN);
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new AuthException(AuthErrorCode.PASSWORD_UNCHANGED);
        }
        passwordResetTokenService.consumeToken(verificationToken);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        tokenService.revokeAllUserTokens(user);
    }

    private String changePasswordSubject(User user) {
        return "change-password:" + user.getId() + ":" + normalize(user.getEmail());
    }

    private User getPasswordChangeUser() {
        User user = userService.getCurrentUser();
        validateAccountStatus(user);
        if (user.getProvider() != Provider.LOCAL) {
            throw new AuthException(AuthErrorCode.PASSWORD_RESET_NOT_SUPPORTED);
        }
        return user;
    }


    private User checkEmailValid(String email) {
        return  userRepository.findByEmail(email)
                .filter(userCheck -> userCheck.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() ->
                        new AuthException(AuthErrorCode.USER_NOT_FOUND));
    }

    private void validateAccountStatus(User user) {

        switch (user.getStatus()) {

            case PENDING ->
                    throw new AuthException(
                            AuthErrorCode.ACCOUNT_NOT_VERIFIED
                    );

            case LOCKED ->
                    throw new AuthException(
                            AuthErrorCode.ACCOUNT_LOCKED
                    );

            case DELETED ->
                    throw new AuthException(
                            AuthErrorCode.INVALID_CREDENTIALS
                    );

            case ACTIVE -> {
                // Account is valid
            }
        }
    }

    /*
        Create user with status pending
     */
    private User createPendingUser(
            RegisterRequestDTO request,
            String normalizedEmail
    ) {

        if (userRepository.existsByUsername(
                request.getUsername()
        )) {
            throw new AuthException(
                    AuthErrorCode.USERNAME_ALREADY_EXISTS
            );
        }

        User user = User.builder()
                .email(normalizedEmail)
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .username(request.getUsername())
                .role(UserRole.USER)
                .status(UserStatus.PENDING)
                .build();

        return userRepository.save(user);
    }

    /*
        Normalize email
     */
    private String normalize(String email) {
        return email == null
                ? null
                : email.trim().toLowerCase();
    }

    private String normalizeDisplayName(String displayName, String username) {
        return displayName == null || displayName.isBlank()
                ? username
                : displayName.trim().replaceAll("\\s+", "_");
    }

    private User handleExistingUser(
            User existingUser,
            RegisterRequestDTO request
    ) {
        switch (existingUser.getStatus()) {
            case ACTIVE -> throw new AuthException(AuthErrorCode.EMAIL_ALREADY_EXISTS);
            case LOCKED -> throw new AuthException(AuthErrorCode.ACCOUNT_LOCKED);
            case DELETED -> throw new AuthException(AuthErrorCode.INVALID_CREDENTIALS);
            case PENDING -> { /* Allow the owner to restart email verification. */ }
        }

        String username = resolveUsername(
                request.getUsername(),
                existingUser
        );

        existingUser.setUsername(username);
        existingUser.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        existingUser.setRole(UserRole.USER);
        existingUser.setStatus(UserStatus.PENDING);

        return existingUser;
    }

    private String resolveUsername(
            String requestedUsername,
            User existingUser
    ) {

        if (requestedUsername.equals(
                existingUser.getUsername()
        )) {
            return requestedUsername;
        }

        if (userRepository.existsByUsername(
                requestedUsername
        )) {
            throw new AuthException(
                    AuthErrorCode.USERNAME_ALREADY_EXISTS
            );
        }

        return requestedUsername;
    }
}
