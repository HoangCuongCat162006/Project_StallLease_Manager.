package com.stalllease.manager.settings.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SystemSettingUpdateRequest(
        @NotBlank(message = "Giá trị cấu hình không được để trống")
        @Size(max = 500, message = "Giá trị cấu hình không được vượt quá 500 ký tự")
        String value
) {
}
