package com.stalllease.manager.task.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminTaskResponse(
        String id,
        AdminTaskType type,
        AdminTaskPriority priority,
        String title,
        String description,
        String relatedCode,
        String tenantName,
        BigDecimal amount,
        LocalDateTime dueAt,
        String actionUrl,
        LocalDateTime createdAt
) {
}
