package com.stalllease.manager.notification.repository;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.notification.entity.Notification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientOrderByCreatedAtDesc(AppUser recipient);

    Optional<Notification> findByIdAndRecipient(Long id, AppUser recipient);

    Optional<Notification> findByRecipientAndNotificationKey(AppUser recipient, String notificationKey);

    long countByRecipientAndReadAtIsNull(AppUser recipient);
}
