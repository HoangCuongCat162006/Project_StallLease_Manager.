package com.stalllease.manager.settings.dto;

public record SystemSettingResponse(
        String key,
        String value,
        String description
) {
}
