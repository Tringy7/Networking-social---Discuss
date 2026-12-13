package com.discuss.discuss.controller.auth;

import com.discuss.discuss.dto.auth.ForgotPasswordDTO;
import com.discuss.discuss.dto.auth.VerifyEmailRequestDTO;
import com.discuss.discuss.dto.common.ApiResponse;
import com.discuss.discuss.service.auth.LocalAuthService;
import com.discuss.discuss.utils.CookieUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Password recovery and authenticated password change endpoints. */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class PasswordController {

    private final LocalAuthService localAuthService;
    private final CookieUtil cookieUtil;

    public record RequestEmailDTO(@NotBlank @Email String email) {}
    public record ChangePasswordOtpDTO(@NotBlank @Pattern(regexp = "\\d{6}") String code) {}

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(@Valid @RequestBody RequestEmailDTO request) {
        String message = localAuthService.forgotPassword(request.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(message));
    }

    @PostMapping("/forgot-password/verify")
    public ResponseEntity<ApiResponse> verifyForgotPassword(@Valid @RequestBody VerifyEmailRequestDTO request) {
        String resetToken = localAuthService.verifyForgotPassword(request.getEmail(), request.getCode());
        return ResponseEntity.ok().headers(cookieUtil.buildPasswordResetHeaders(resetToken))
                .body(new ApiResponse("Email verification successful. You can now reset your password."));
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<ApiResponse> resetPassword(
            @CookieValue(name = CookieUtil.RESET_PASSWORD_TOKEN_COOKIE, defaultValue = "") String resetPasswordToken,
            @Valid @RequestBody ForgotPasswordDTO request) {
        localAuthService.resetPassword(resetPasswordToken, request.getPassword());
        ResponseCookie resetPasswordCookie = cookieUtil.clearCookie(
                CookieUtil.RESET_PASSWORD_TOKEN_COOKIE, "/auth/forgot-password/reset");
        return ResponseEntity.ok().headers(cookieUtil.buildClearedAuthHeaders())
                .header(HttpHeaders.SET_COOKIE, resetPasswordCookie.toString())
                .body(new ApiResponse("Password has been reset successfully"));
    }

    @PostMapping("/change-password/request")
    public ResponseEntity<ApiResponse> requestChangePassword() {
        localAuthService.requestChangePasswordOtp();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookieUtil.clearCookie(
                        CookieUtil.CHANGE_PASSWORD_TOKEN_COOKIE, "/auth/change-password").toString())
                .body(new ApiResponse("An OTP has been sent to your account email address."));
    }

    @PostMapping("/change-password/verify")
    public ResponseEntity<ApiResponse> verifyChangePassword(@Valid @RequestBody ChangePasswordOtpDTO request) {
        String token = localAuthService.verifyChangePasswordOtp(request.code());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                        cookieUtil.buildChangePasswordTokenCookie(token).toString())
                .body(new ApiResponse("OTP verified successfully."));
    }

    @PatchMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(
            @CookieValue(name = CookieUtil.CHANGE_PASSWORD_TOKEN_COOKIE, defaultValue = "") String token,
            @Valid @RequestBody ForgotPasswordDTO request) {
        localAuthService.changePassword(token, request.getPassword());
        return ResponseEntity.ok().headers(cookieUtil.buildClearedAuthHeaders())
                .header(HttpHeaders.SET_COOKIE, cookieUtil.clearCookie(
                        CookieUtil.CHANGE_PASSWORD_TOKEN_COOKIE, "/auth/change-password").toString())
                .body(new ApiResponse("Password changed successfully."));
    }
}
