package com.stalllease.manager.notification.service;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.entity.UserRole;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.notification.dto.NotificationResponse;
import com.stalllease.manager.notification.entity.Notification;
import com.stalllease.manager.notification.entity.NotificationSeverity;
import com.stalllease.manager.notification.entity.NotificationType;
import com.stalllease.manager.notification.repository.NotificationRepository;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {

    private static final NumberFormat VND_FORMATTER = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final LeaseContractRepository leaseContractRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            TenantProfileRepository tenantProfileRepository,
            LeaseContractRepository leaseContractRepository,
            PaymentTransactionRepository paymentTransactionRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.leaseContractRepository = leaseContractRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
    }

    @Transactional
    public List<NotificationResponse> myNotifications(String email) {
        AppUser user = getUser(email);
        syncNotifications(user);
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(user).stream()
                .sorted(Comparator
                        .comparing((Notification notification) -> notification.getReadAt() != null)
                        .thenComparing(Notification::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional
    public long unreadCount(String email) {
        AppUser user = getUser(email);
        syncNotifications(user);
        return notificationRepository.countByRecipientAndReadAtIsNull(user);
    }

    @Transactional
    public NotificationResponse markRead(String email, Long notificationId) {
        AppUser user = getUser(email);
        Notification notification = notificationRepository.findByIdAndRecipient(notificationId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thông báo"));
        notification.markRead();
        return NotificationResponse.from(notification);
    }

    @Transactional
    public List<NotificationResponse> markAllRead(String email) {
        AppUser user = getUser(email);
        List<Notification> notifications = notificationRepository.findByRecipientOrderByCreatedAtDesc(user);
        notifications.forEach(Notification::markRead);
        return notifications.stream()
                .map(NotificationResponse::from)
                .toList();
    }

    private AppUser getUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
    }

    private void syncNotifications(AppUser user) {
        if (user.getRole() == UserRole.ADMIN || user.getRole() == UserRole.STAFF) {
            syncContractNotifications(user);
        }
        tenantProfileRepository.findByUserEmailIgnoreCase(user.getEmail())
                .ifPresent(profile -> syncTenantRentNotifications(user, profile));
    }

    private void syncContractNotifications(AppUser user) {
        LocalDate today = LocalDate.now();

        leaseContractRepository.findByStatusAndEndDateBeforeOrderByEndDateAsc(ContractStatus.ACTIVE, today)
                .forEach(contract -> {
                    contract.setStatus(ContractStatus.EXPIRED);
                    contract.getStall().setStatus(StallStatus.AVAILABLE);
                    upsertNotification(
                            user,
                            "CONTRACT_EXPIRED:" + contract.getId(),
                            NotificationType.CONTRACT_EXPIRED,
                            NotificationSeverity.DANGER,
                            "Hợp đồng đã hết hạn",
                            "Hợp đồng " + contract.getContractNumber() + " của gian " + contract.getStall().getCode()
                                    + " đã hết hạn ngày " + contract.getEndDate() + ".",
                            "/admin"
                    );
                });

        leaseContractRepository.findByStatusOrderByCreatedAtDesc(ContractStatus.EXPIRED)
                .forEach(contract -> upsertNotification(
                        user,
                        "CONTRACT_EXPIRED:" + contract.getId(),
                        NotificationType.CONTRACT_EXPIRED,
                        NotificationSeverity.DANGER,
                        "Hợp đồng đã hết hạn",
                        "Hợp đồng " + contract.getContractNumber() + " của gian " + contract.getStall().getCode()
                                + " cần được gia hạn hoặc thanh lý.",
                        "/admin"
                ));

        leaseContractRepository.findByStatusAndEndDateBetweenOrderByEndDateAsc(
                ContractStatus.ACTIVE,
                today,
                today.plusDays(30)
        ).forEach(contract -> {
            long daysLeft = ChronoUnit.DAYS.between(today, contract.getEndDate());
            upsertNotification(
                    user,
                    "CONTRACT_EXPIRING:" + contract.getId(),
                    NotificationType.CONTRACT_EXPIRING,
                    NotificationSeverity.WARNING,
                    "Hợp đồng sắp hết hạn",
                    "Hợp đồng " + contract.getContractNumber() + " của gian " + contract.getStall().getCode()
                            + " còn " + daysLeft + " ngày trước khi hết hạn.",
                    "/admin"
            );
        });
    }

    private void syncTenantRentNotifications(AppUser user, TenantProfile profile) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueSoon = now.plusDays(7);
        paymentTransactionRepository
                .findByLeaseContractTenantProfileAndTypeOrderByDueAtDescCreatedAtDesc(profile, PaymentType.MONTHLY_RENT)
                .stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.UNPAID || payment.getStatus() == PaymentStatus.OVERDUE)
                .forEach(payment -> {
                    if (payment.getStatus() == PaymentStatus.UNPAID
                            && payment.getDueAt() != null
                            && payment.getDueAt().isBefore(now)) {
                        payment.setStatus(PaymentStatus.OVERDUE);
                    }

                    if (payment.getStatus() == PaymentStatus.OVERDUE) {
                        upsertRentNotification(
                                user,
                                payment,
                                NotificationType.RENT_OVERDUE,
                                NotificationSeverity.DANGER,
                                "Hóa đơn tiền thuê quá hạn",
                                "Hóa đơn kỳ " + payment.getBillingPeriod() + " đã quá hạn, số tiền "
                                        + formatVnd(payment.getAmount()) + "."
                        );
                    } else if (payment.getDueAt() == null || !payment.getDueAt().isAfter(dueSoon)) {
                        String dueLabel = payment.getDueAt() == null
                                ? "ngày đến hạn"
                                : payment.getDueAt().toLocalDate().toString();
                        upsertRentNotification(
                                user,
                                payment,
                                NotificationType.RENT_DUE_SOON,
                                NotificationSeverity.WARNING,
                                "Sắp đến hạn thanh toán",
                                "Hóa đơn kỳ " + payment.getBillingPeriod() + " cần thanh toán trước "
                                        + dueLabel + ", số tiền " + formatVnd(payment.getAmount()) + "."
                        );
                    }
                });
    }

    private void upsertRentNotification(
            AppUser user,
            PaymentTransaction payment,
            NotificationType type,
            NotificationSeverity severity,
            String title,
            String message
    ) {
        upsertNotification(
                user,
                type.name() + ":" + payment.getId(),
                type,
                severity,
                title,
                message,
                "/tenant/payments"
        );
    }

    private void upsertNotification(
            AppUser user,
            String key,
            NotificationType type,
            NotificationSeverity severity,
            String title,
            String message,
            String actionUrl
    ) {
        Notification notification = notificationRepository.findByRecipientAndNotificationKey(user, key)
                .orElseGet(() -> new Notification(user, key));
        notification.setType(type);
        notification.setSeverity(severity);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setActionUrl(actionUrl);
        notificationRepository.save(notification);
    }

    private String formatVnd(java.math.BigDecimal value) {
        return VND_FORMATTER.format(value);
    }
}
