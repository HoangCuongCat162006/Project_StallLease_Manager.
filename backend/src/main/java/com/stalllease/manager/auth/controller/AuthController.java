package com.stalllease.manager.auth.controller;

import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.EmailVerificationChallengeResponse;
import com.stalllease.manager.auth.dto.EmailVerificationRequest;
import com.stalllease.manager.auth.dto.ForgotPasswordRequest;
import com.stalllease.manager.auth.dto.ForgotPasswordResponse;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.auth.dto.MessageResponse;
import com.stalllease.manager.auth.dto.RegisterRequest;
import com.stalllease.manager.auth.dto.ResendEmailVerificationRequest;
import com.stalllease.manager.auth.dto.ResetPasswordRequest;
import com.stalllease.manager.auth.dto.UserProfileResponse;
import com.stalllease.manager.auth.service.AuthService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public EmailVerificationChallengeResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/verify-email")
    public AuthResponse verifyEmail(@Valid @RequestBody EmailVerificationRequest request) {
        return authService.verifyEmail(request);
    }

    @PostMapping("/resend-verification")
    public EmailVerificationChallengeResponse resendEmailVerification(
            @Valid @RequestBody ResendEmailVerificationRequest request
    ) {
        return authService.resendEmailVerification(request);
    }

    @GetMapping("/me")
    public UserProfileResponse me(Principal principal) {
        return authService.me(principal.getName());
    }

    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return new MessageResponse("Mật khẩu đã được đặt lại thành công");
    }
}
