package com.stalllease.manager.notification.dto;

import com.stalllease.manager.notification.entity.Notification;
import com.stalllease.manager.notification.entity.NotificationSeverity;
import com.stalllease.manager.notification.entity.NotificationType;
import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        NotificationType type,
        NotificationSeverity severity,
        String title,
        String message,
        String actionUrl,
        boolean unread,
        LocalDateTime readAt,
        LocalDateTime createdAt
) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getSeverity(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getActionUrl(),
                notification.getReadAt() == null,
                notification.getReadAt(),
                notification.getCreatedAt()
        );
    }
}
