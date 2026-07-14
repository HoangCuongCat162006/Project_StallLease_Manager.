package com.stalllease.manager.notification.controller;

import com.stalllease.manager.notification.dto.NotificationResponse;
import com.stalllease.manager.notification.service.NotificationService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> notifications(Principal principal) {
        return notificationService.myNotifications(principal.getName());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(Principal principal) {
        return Map.of("unreadCount", notificationService.unreadCount(principal.getName()));
    }

    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markRead(@PathVariable Long notificationId, Principal principal) {
        return notificationService.markRead(principal.getName(), notificationId);
    }

    @PatchMapping("/read-all")
    public List<NotificationResponse> markAllRead(Principal principal) {
        return notificationService.markAllRead(principal.getName());
    }
}
