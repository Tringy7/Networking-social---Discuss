package com.discuss.discuss.service.auth;

import com.discuss.discuss.service.auth.*;

import com.discuss.discuss.dto.auth.AuthResult;
import com.discuss.discuss.dto.auth.LoginRequestDTO;
import com.discuss.discuss.dto.auth.RegisterRequestDTO;
import com.discuss.discuss.dto.auth.AuthResponseDTO;
import com.discuss.discuss.enums.OtpPurpose;
import com.discuss.discuss.enums.UserRole;
import com.discuss.discuss.mapper.auth.AuthMapper;
import com.discuss.discuss.service.auth.email.EmailVerificationService;
import com.discuss.discuss.service.auth.email.OtpService;
import com.discuss.discuss.service.user.UserProfileService;
import com.discuss.discuss.service.user.UserPrivacyService;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.enums.Provider;
import com.discuss.discuss.enums.UserStatus;
import com.discuss.discuss.exception.auth.AuthErrorCode;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.repository.UserRepository;
import com.discuss.discuss.service.auth.email.PasswordResetTokenService;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalAuthServiceTest {

    @Mock UserRepository users;
    @Mock AuthenticationManagerBuilder authenticationManagerBuilder;
    @Mock AuthenticationManager authenticationManager;
    @Mock TokenService tokens;
    @Mock UserService userService;
    @Mock PasswordResetTokenService passwordResetTokens;
    @Mock PasswordEncoder passwordEncoder;
    @Mock EmailVerificationService verification;
    @Mock OtpService otp;
    @Mock AuthMapper mapper;
    @Mock UserProfileService profiles;
    @Mock UserPrivacyService privacy;

    @InjectMocks LocalAuthService auth;

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void issuesTokensForActiveAccount() {
        User user = user(UserStatus.ACTIVE);
        authenticateAs(user);
        AuthResult result = new AuthResult(user, "access", "refresh");
        when(tokens.issueTokens(user)).thenReturn(result);

        assertThat(auth.login(credentials())).isSameAs(result);
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("tri");
    }

    @ParameterizedTest
    @CsvSource({
            "PENDING, ACCOUNT_NOT_VERIFIED",
            "LOCKED, ACCOUNT_LOCKED",
            "DELETED, INVALID_CREDENTIALS"
    })
    void rejectsInactiveAccounts(UserStatus status, AuthErrorCode code) {
        authenticateAs(user(status));

        assertThatExceptionOfType(AuthException.class)
                .isThrownBy(() -> auth.login(credentials()))
                .extracting(AuthException::getError).isEqualTo(code);
        verifyNoInteractions(tokens);
    }

    @Test
    void mapsBadCredentialsAndDoesNotIssueTokens() {
        when(authenticationManagerBuilder.getObject()).thenReturn(authenticationManager);
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad password"));

        assertThatExceptionOfType(AuthException.class)
                .isThrownBy(() -> auth.login(credentials()))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.INVALID_CREDENTIALS);
        verifyNoInteractions(users, tokens);
    }

    @Test
    void rejectsPasswordResetForGoogleAccount() {
        User user = user(UserStatus.ACTIVE);
        user.setProvider(Provider.GOOGLE);
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        assertThatExceptionOfType(AuthException.class)
                .isThrownBy(() -> auth.forgotPassword(" TRI@EXAMPLE.COM "))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.PASSWORD_RESET_NOT_SUPPORTED);
        verifyNoInteractions(passwordResetTokens, tokens);
    }

    @Test
    void doesNotConsumeResetTokenWhenPasswordIsUnchanged() {
        User user = user(UserStatus.ACTIVE);
        when(passwordResetTokens.getEmailByToken("reset-token")).thenReturn(user.getEmail());
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("unchanged", user.getPassword())).thenReturn(true);

        assertThatExceptionOfType(AuthException.class)
                .isThrownBy(() -> auth.resetPassword("reset-token", "unchanged"))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.PASSWORD_UNCHANGED);
        verify(passwordResetTokens, never()).consumeToken(any());
        verify(users, never()).save(any());
        verifyNoInteractions(tokens);
    }

    @Test
    void requiresChangePasswordTokenBoundToCurrentUserAndPurpose() {
        User user = user(UserStatus.ACTIVE);
        when(userService.getCurrentUser()).thenReturn(user);
        when(passwordResetTokens.getEmailByToken("recovery-token")).thenReturn(user.getEmail());

        assertThatExceptionOfType(AuthException.class)
                .isThrownBy(() -> auth.changePassword("recovery-token", "new-password"))
                .extracting(AuthException::getError).isEqualTo(AuthErrorCode.INVALID_RESET_TOKEN);
        verify(passwordResetTokens, never()).consumeToken(any());
        verifyNoInteractions(passwordEncoder, users, tokens);
    }

    @Test
    void registerCreatesPendingLocalAccountWithEncodedPasswordAndNormalizedEmail() {
        var request = registration();
        when(passwordEncoder.encode("password123")).thenReturn("hash");
        when(users.save(any())).thenAnswer(call -> call.getArgument(0));
        when(verification.generateAndSendOtp(OtpPurpose.VERIFY_EMAIL, "tri@example.com", "tri"))
                .thenReturn("sent");
        var response = mock(AuthResponseDTO.class);
        when(mapper.toResponse(any(), eq("sent"))).thenReturn(response);

        assertThat(auth.register(request)).isSameAs(response);
        verify(users).save(argThat(u -> u.getUsername().equals("tri") && u.getEmail().equals("tri@example.com")
                && u.getPassword().equals("hash") && u.getStatus() == UserStatus.PENDING
                && u.getRole() == UserRole.USER && u.getProvider() == Provider.LOCAL));
        verify(profiles).upsertDisplayName(any(User.class), eq("Tri_Nguyen"));
        verifyNoInteractions(tokens);
    }

    @Test
    void registerRejectsActiveEmailWithoutSendingOtp() {
        when(users.findByEmail("tri@example.com")).thenReturn(Optional.of(user(UserStatus.ACTIVE)));
        assertError(() -> auth.register(registration()), AuthErrorCode.EMAIL_ALREADY_EXISTS);
        verifyNoInteractions(verification, profiles, tokens);
        verify(users, never()).save(any());
    }

    @Test
    void registerRejectsTakenUsernameForNewAccount() {
        when(users.existsByUsername("tri")).thenReturn(true);
        assertError(() -> auth.register(registration()), AuthErrorCode.USERNAME_ALREADY_EXISTS);
        verifyNoInteractions(verification, profiles, passwordEncoder);
    }

    @Test
    void registerRefreshesPendingAccountAndUsesUsernameForBlankDisplayName() {
        var user = user(UserStatus.PENDING);
        var request = registration();
        request.setDisplayName(" ");
        when(users.findByEmail("tri@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("password123")).thenReturn("new-hash");
        auth.register(request);
        assertThat(user.getPassword()).isEqualTo("new-hash");
        assertThat(user.getStatus()).isEqualTo(UserStatus.PENDING);
        verify(profiles).upsertDisplayName(user, "tri");
        verify(users, never()).save(any());
    }

    @Test
    void resendOtpNormalizesEmailBeforeDelegating() {
        auth.resendOtp(" TRI@EXAMPLE.COM ");
        verify(verification).resendCode("tri@example.com");
    }

    @Test
    void verifyEmailAndIssueTokensActivatesAccountAndCreatesProfileAndPrivacy() {
        var user = user(UserStatus.PENDING);
        when(users.findByEmail("tri@example.com")).thenReturn(Optional.of(user));
        auth.verifyEmailAndIssueTokens(" TRI@EXAMPLE.COM ", "123456");
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        verify(verification).verifyCode("tri@example.com", "123456");
        verify(profiles).createProfileIfAbsent(user, "tri");
        verify(privacy).createDefaultPrivacy(user);
        // Despite the method name, this implementation activates the account; login issues tokens separately.
        verifyNoInteractions(tokens);
    }

    @Test
    void verifyEmailAndIssueTokensStopsWhenOtpVerificationFails() {
        doThrow(new AuthException(AuthErrorCode.INVALID_VERIFICATION_CODE))
                .when(verification).verifyCode("tri@example.com", "wrong");
        assertError(() -> auth.verifyEmailAndIssueTokens("tri@example.com", "wrong"),
                AuthErrorCode.INVALID_VERIFICATION_CODE);
        verifyNoInteractions(users, profiles, privacy, tokens);
    }

    @Test
    void forgotPasswordSendsRecoveryOtpForActiveLocalAccount() {
        var user = user(UserStatus.ACTIVE);
        when(users.findByEmail("tri@example.com")).thenReturn(Optional.of(user));
        when(verification.generateAndSendOtp(OtpPurpose.FORGOT_PASSWORD, user.getEmail(), "tri"))
                .thenReturn("sent");
        assertThat(auth.forgotPassword(" TRI@EXAMPLE.COM ")).isEqualTo("sent");
    }

    @Test
    void verifyForgotPasswordIssuesTokenOnlyAfterOtpVerification() {
        when(passwordResetTokens.generateToken("tri@example.com")).thenReturn("reset-token");
        assertThat(auth.verifyForgotPassword(" TRI@EXAMPLE.COM ", "123456")).isEqualTo("reset-token");
        var order = inOrder(verification, passwordResetTokens);
        order.verify(verification).verifyCodeForForgotPassword("tri@example.com", "123456");
        order.verify(passwordResetTokens).generateToken("tri@example.com");
    }

    @Test
    void resetPasswordStoresEncodedPasswordRevokesSessionsAndConsumesToken() {
        var user = user(UserStatus.ACTIVE);
        when(passwordResetTokens.getEmailByToken("reset-token")).thenReturn(user.getEmail());
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");
        auth.resetPassword("reset-token", "new-password");
        assertThat(user.getPassword()).isEqualTo("new-hash");
        verify(users).save(user);
        verify(tokens).revokeAllUserTokens(user);
        verify(passwordResetTokens).consumeToken("reset-token");
    }

    @Test
    void requestChangePasswordOtpUsesCurrentLocalAccount() {
        var user = user(UserStatus.ACTIVE);
        when(userService.getCurrentUser()).thenReturn(user);
        when(verification.generateAndSendOtp(OtpPurpose.CHANGE_PASSWORD, user.getEmail(), "tri"))
                .thenReturn("sent");
        assertThat(auth.requestChangePasswordOtp()).isEqualTo("sent");
    }

    @Test
    void verifyChangePasswordOtpBindsTokenToPurposeAndCurrentAccount() {
        var user = user(UserStatus.ACTIVE);
        when(userService.getCurrentUser()).thenReturn(user);
        when(otp.verifyOtp(OtpPurpose.CHANGE_PASSWORD, user.getEmail(), "123456")).thenReturn(true);
        when(passwordResetTokens.generateToken("change-password:1:tri@example.com")).thenReturn("change-token");
        assertThat(auth.verifyChangePasswordOtp("123456")).isEqualTo("change-token");
    }

    @Test
    void verifyChangePasswordOtpRejectsIncorrectCodeWithoutIssuingToken() {
        when(userService.getCurrentUser()).thenReturn(user(UserStatus.ACTIVE));
        assertError(() -> auth.verifyChangePasswordOtp("wrong"), AuthErrorCode.INVALID_VERIFICATION_CODE);
        verifyNoInteractions(passwordResetTokens);
    }

    @Test
    void changePasswordConsumesBoundTokenAndRevokesExistingSessions() {
        var user = user(UserStatus.ACTIVE);
        when(userService.getCurrentUser()).thenReturn(user);
        when(passwordResetTokens.getEmailByToken("change-token")).thenReturn("change-password:1:tri@example.com");
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");
        auth.changePassword("change-token", "new-password");
        assertThat(user.getPassword()).isEqualTo("new-hash");
        verify(users).save(user);
        verify(passwordResetTokens).consumeToken("change-token");
        verify(tokens).revokeAllUserTokens(user);
    }

    private RegisterRequestDTO registration() {
        var request = new RegisterRequestDTO();
        request.setUsername("tri");
        request.setDisplayName(" Tri Nguyen ");
        request.setEmail(" TRI@EXAMPLE.COM ");
        request.setPassword("password123");
        request.setConfirmPassword("password123");
        return request;
    }

    private void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable action, AuthErrorCode error) {
        assertThatExceptionOfType(AuthException.class).isThrownBy(action)
                .extracting(AuthException::getError).isEqualTo(error);
    }

    private void authenticateAs(User user) {
        when(authenticationManagerBuilder.getObject()).thenReturn(authenticationManager);
        when(authenticationManager.authenticate(any())).thenReturn(
                UsernamePasswordAuthenticationToken.authenticated(user.getUsername(), null, List.of()));
        when(users.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
    }

    private static LoginRequestDTO credentials() {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("tri");
        request.setPassword("test-password");
        return request;
    }

    private static User user(UserStatus status) {
        return User.builder().id(1L).username("tri").email("tri@example.com")
                .password("encoded-password").status(status).build();
    }
}
