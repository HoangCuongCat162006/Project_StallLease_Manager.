package com.stalllease.manager.auth.dto;

import java.time.LocalDateTime;

public record AuthResponse(
        String accessToken,
        String tokenType,
        LocalDateTime expiresAt,
        UserProfileResponse user
) {
}
