package com.stalllease.manager.auth.dto;

import java.time.LocalDateTime;

public record EmailVerificationChallengeResponse(
        String message,
        String email,
        String demoOtp,
        LocalDateTime expiresAt,
        LocalDateTime resendAvailableAt,
        int resendsRemaining
) {
}
