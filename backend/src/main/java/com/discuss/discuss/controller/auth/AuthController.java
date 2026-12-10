package com.discuss.discuss.controller.auth;

import com.discuss.discuss.dto.auth.*;
import com.discuss.discuss.dto.common.ApiResponse;
import com.discuss.discuss.exception.auth.AuthErrorCode;
import com.discuss.discuss.exception.auth.AuthException;
import com.discuss.discuss.mapper.auth.AuthMapper;
import com.discuss.discuss.service.auth.LocalAuthService;
import com.discuss.discuss.service.auth.TokenService;
import com.discuss.discuss.service.auth.social.SocialAuthService;
import com.discuss.discuss.service.auth.email.EmailService;
import com.discuss.discuss.utils.CookieUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Registration, email verification and sign-in endpoints. */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthMapper authMapper;
    private final LocalAuthService localAuthService;
    private final SocialAuthService socialAuthService;
    private final TokenService tokenService;
    private final CookieUtil cookieUtil;
    private final EmailService emailService;

    public record SocialLoginRequestDTO(@NotBlank String token) {}
    public record ResendOtpRequestDTO(@NotBlank @Email String email) {}

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(localAuthService.register(request));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequestDTO request) {
        localAuthService.verifyEmailAndIssueTokens(request.getEmail(), request.getCode());
        return ResponseEntity.ok(new ApiResponse("Email verified successfully"));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse> resendOtp(@Valid @RequestBody ResendOtpRequestDTO request) {
        localAuthService.resendOtp(request.email());
        return ResponseEntity.ok(new ApiResponse("Verification code has been sent"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse> refresh(
            @CookieValue(name = CookieUtil.REFRESH_TOKEN_COOKIE, defaultValue = "") String refreshToken) {
        if (refreshToken.isBlank()) throw new AuthException(AuthErrorCode.INVALID_REFRESH_TOKEN);
        AuthResult result = tokenService.refreshToken(refreshToken);
        return ResponseEntity.ok().headers(cookieUtil.buildAuthHeaders(result))
                .body(new ApiResponse("Token refreshed successfully"));
    }

    @PostMapping("/social/{provider}")
    public ResponseEntity<AuthResponseDTO> loginWithSocial(@PathVariable String provider,
            @Valid @RequestBody SocialLoginRequestDTO request) {
        AuthResult result = socialAuthService.loginWithProvider(provider, request.token());
        return ResponseEntity.ok().headers(cookieUtil.buildAuthHeaders(result))
                .body(authMapper.toResponse(result.getUser(), "Login with " + provider + " successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        AuthResult result = localAuthService.login(request);
        return ResponseEntity.ok().headers(cookieUtil.buildAuthHeaders(result))
                .body(authMapper.toResponse(result.getUser(), "Login successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(
            @CookieValue(name = CookieUtil.REFRESH_TOKEN_COOKIE, defaultValue = "") String refreshToken) {
        tokenService.revokeRefreshToken(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        cookieUtil.clearCookie(CookieUtil.ACCESS_TOKEN_COOKIE, "/").toString())
                .header(HttpHeaders.SET_COOKIE,
                        cookieUtil.clearCookie(CookieUtil.REFRESH_TOKEN_COOKIE, "/auth").toString())
                .body(new ApiResponse("Logout successfully"));
    }
}
