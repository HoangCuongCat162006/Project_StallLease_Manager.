package com.stalllease.manager.auth.dto;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.entity.UserRole;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        UserRole role,
        boolean enabled,
        boolean emailVerified
) {
    public static UserProfileResponse from(AppUser user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isEnabled(),
                user.isEmailVerified()
        );
    }
}
