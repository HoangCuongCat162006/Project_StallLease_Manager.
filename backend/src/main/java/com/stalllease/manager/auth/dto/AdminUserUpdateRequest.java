package com.stalllease.manager.auth.dto;

import com.stalllease.manager.auth.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminUserUpdateRequest(
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 120, message = "Họ tên không được vượt quá 120 ký tự")
        String fullName,

        @Size(max = 30, message = "Số điện thoại không được vượt quá 30 ký tự")
        String phone,

        @NotNull(message = "Vai trò không được để trống")
        UserRole role,

        boolean enabled,
        boolean emailVerified
) {
}
