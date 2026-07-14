package com.stalllease.manager.tenant.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TenantDashboardActionResponse(
        String type,
        String severity,
        String title,
        String description,
        String actionUrl,
        LocalDateTime dueAt,
        BigDecimal amount
) {
}
