package com.stalllease.manager.task.service;

import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.task.dto.AdminTaskPriority;
import com.stalllease.manager.task.dto.AdminTaskResponse;
import com.stalllease.manager.task.dto.AdminTaskType;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminTaskService {

    private final LeaseApplicationRepository leaseApplicationRepository;
    private final LeaseContractRepository leaseContractRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    public AdminTaskService(
            LeaseApplicationRepository leaseApplicationRepository,
            LeaseContractRepository leaseContractRepository,
            PaymentTransactionRepository paymentTransactionRepository
    ) {
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.leaseContractRepository = leaseContractRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
    }

    @Transactional
    public List<AdminTaskResponse> tasks(AdminTaskType type, AdminTaskPriority priority) {
        markExpiredContracts();
        markOverdueRentInvoices();

        List<AdminTaskResponse> tasks = new ArrayList<>();
        addApplicationReviewTasks(tasks);
        addDepositFollowUpTasks(tasks);
        addContractTasks(tasks);
        addRentInvoiceTasks(tasks);

        return tasks.stream()
                .filter(task -> type == null || task.type() == type)
                .filter(task -> priority == null || task.priority() == priority)
                .sorted(Comparator
                        .comparing(AdminTaskResponse::priority, Comparator.comparingInt(this::priorityRank).reversed())
                        .thenComparing(AdminTaskResponse::dueAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Transactional
    public byte[] exportTasksCsv(AdminTaskType type, AdminTaskPriority priority) {
        StringBuilder csv = new StringBuilder("\ufeff");
        csv.append("Ma viec,Loai,Uu tien,Tieu de,Khach thue,Ma lien quan,So tien,Han xu ly,Noi dung\n");
        tasks(type, priority).forEach(task -> csv
                .append(csv(task.id())).append(',')
                .append(csv(task.type().name())).append(',')
                .append(csv(task.priority().name())).append(',')
                .append(csv(task.title())).append(',')
                .append(csv(task.tenantName())).append(',')
                .append(csv(task.relatedCode())).append(',')
                .append(task.amount() == null ? "" : task.amount()).append(',')
                .append(csv(task.dueAt() == null ? "" : task.dueAt().toString())).append(',')
                .append(csv(task.description())).append('\n'));
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void addApplicationReviewTasks(List<AdminTaskResponse> tasks) {
        LocalDateTime now = LocalDateTime.now();
        leaseApplicationRepository.findByStatusOrderByCreatedAtDesc(LeaseApplicationStatus.PENDING)
                .forEach(application -> {
                    LocalDateTime createdAt = nullToNow(application.getCreatedAt());
                    long waitingHours = ChronoUnit.HOURS.between(createdAt, now);
                    AdminTaskPriority priority = waitingHours >= 48 ? AdminTaskPriority.HIGH : AdminTaskPriority.MEDIUM;
                    tasks.add(new AdminTaskResponse(
                            "APP_REVIEW:" + application.getId(),
                            AdminTaskType.LEASE_APPLICATION_REVIEW,
                            priority,
                            "Duyệt đơn thuê mới",
                            application.getTenantProfile().getDisplayName() + " đang chờ duyệt đơn thuê gian "
                                    + application.getStall().getCode() + ".",
                            application.getStall().getCode(),
                            application.getTenantProfile().getDisplayName(),
                            application.getStall().getMonthlyPrice(),
                            createdAt.plusDays(2),
                            "/admin",
                            createdAt
                    ));
                });
    }

    private void addDepositFollowUpTasks(List<AdminTaskResponse> tasks) {
        leaseApplicationRepository.findByStatusOrderByCreatedAtDesc(LeaseApplicationStatus.DEPOSIT_PENDING)
                .forEach(application -> paymentTransactionRepository
                        .findFirstByLeaseApplicationAndTypeOrderByCreatedAtDesc(application, PaymentType.DEPOSIT)
                        .filter(payment -> payment.getStatus() == PaymentStatus.UNPAID || payment.getStatus() == PaymentStatus.OVERDUE)
                        .ifPresent(payment -> tasks.add(new AdminTaskResponse(
                                "DEPOSIT_FOLLOW_UP:" + payment.getId(),
                                AdminTaskType.DEPOSIT_FOLLOW_UP,
                                payment.getStatus() == PaymentStatus.OVERDUE ? AdminTaskPriority.HIGH : AdminTaskPriority.MEDIUM,
                                "Nhắc khách đặt cọc",
                                application.getTenantProfile().getDisplayName() + " chưa hoàn tất đặt cọc cho gian "
                                        + application.getStall().getCode() + ".",
                                application.getStall().getCode(),
                                application.getTenantProfile().getDisplayName(),
                                payment.getAmount(),
                                payment.getDueAt(),
                                "/admin",
                                nullToNow(payment.getCreatedAt())
                        ))));
    }

    private void addContractTasks(List<AdminTaskResponse> tasks) {
        LocalDate today = LocalDate.now();
        leaseContractRepository.findByStatusOrderByCreatedAtDesc(ContractStatus.EXPIRED)
                .forEach(contract -> tasks.add(contractTask(
                        contract,
                        AdminTaskType.CONTRACT_EXPIRED,
                        AdminTaskPriority.URGENT,
                        "Xử lý hợp đồng đã hết hạn",
                        "Hợp đồng " + contract.getContractNumber() + " của gian " + contract.getStall().getCode()
                                + " cần gia hạn hoặc thanh lý.",
                        contract.getEndDate().atStartOfDay()
                )));

        leaseContractRepository.findByStatusAndEndDateBetweenOrderByEndDateAsc(
                ContractStatus.ACTIVE,
                today,
                today.plusDays(30)
        ).forEach(contract -> {
            long daysLeft = ChronoUnit.DAYS.between(today, contract.getEndDate());
            tasks.add(contractTask(
                    contract,
                    AdminTaskType.CONTRACT_EXPIRING,
                    daysLeft <= 7 ? AdminTaskPriority.HIGH : AdminTaskPriority.MEDIUM,
                    "Chuẩn bị gia hạn hợp đồng",
                    "Hợp đồng " + contract.getContractNumber() + " còn " + daysLeft + " ngày trước khi hết hạn.",
                    contract.getEndDate().atStartOfDay()
            ));
        });
    }

    private AdminTaskResponse contractTask(
            LeaseContract contract,
            AdminTaskType type,
            AdminTaskPriority priority,
            String title,
            String description,
            LocalDateTime dueAt
    ) {
        return new AdminTaskResponse(
                type.name() + ":" + contract.getId(),
                type,
                priority,
                title,
                description,
                contract.getContractNumber(),
                contract.getTenantProfile().getDisplayName(),
                contract.getMonthlyRent(),
                dueAt,
                "/admin",
                nullToNow(contract.getCreatedAt())
        );
    }

    private void addRentInvoiceTasks(List<AdminTaskResponse> tasks) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueSoon = now.plusDays(7);

        paymentTransactionRepository.findByTypeOrderByDueAtDescCreatedAtDesc(PaymentType.MONTHLY_RENT).stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.UNPAID || payment.getStatus() == PaymentStatus.OVERDUE)
                .forEach(payment -> {
                    if (payment.getDueAt() != null && payment.getDueAt().isBefore(now)) {
                        payment.setStatus(PaymentStatus.OVERDUE);
                    }

                    if (payment.getStatus() == PaymentStatus.OVERDUE) {
                        tasks.add(rentTask(
                                payment,
                                AdminTaskType.RENT_OVERDUE,
                                AdminTaskPriority.URGENT,
                                "Thu hồi công nợ quá hạn",
                                "Hóa đơn kỳ " + payment.getBillingPeriod() + " của "
                                        + payment.getLeaseContract().getTenantProfile().getDisplayName()
                                        + " đã quá hạn."
                        ));
                    } else if (payment.getDueAt() == null || !payment.getDueAt().isAfter(dueSoon)) {
                        tasks.add(rentTask(
                                payment,
                                AdminTaskType.RENT_DUE_SOON,
                                AdminTaskPriority.HIGH,
                                "Theo dõi hóa đơn sắp đến hạn",
                                "Hóa đơn kỳ " + payment.getBillingPeriod() + " của "
                                        + payment.getLeaseContract().getTenantProfile().getDisplayName()
                                        + " cần được nhắc thanh toán."
                        ));
                    }
                });
    }

    private AdminTaskResponse rentTask(
            PaymentTransaction payment,
            AdminTaskType type,
            AdminTaskPriority priority,
            String title,
            String description
    ) {
        return new AdminTaskResponse(
                type.name() + ":" + payment.getId(),
                type,
                priority,
                title,
                description,
                payment.getLeaseContract().getContractNumber(),
                payment.getLeaseContract().getTenantProfile().getDisplayName(),
                payment.getAmount(),
                payment.getDueAt(),
                "/admin",
                nullToNow(payment.getCreatedAt())
        );
    }

    private void markExpiredContracts() {
        leaseContractRepository.findByStatusAndEndDateBeforeOrderByEndDateAsc(ContractStatus.ACTIVE, LocalDate.now())
                .forEach(contract -> {
                    contract.setStatus(ContractStatus.EXPIRED);
                    contract.getStall().setStatus(StallStatus.AVAILABLE);
                });
    }

    private void markOverdueRentInvoices() {
        paymentTransactionRepository.findByTypeAndStatusAndDueAtBefore(
                PaymentType.MONTHLY_RENT,
                PaymentStatus.UNPAID,
                LocalDateTime.now()
        ).forEach(payment -> payment.setStatus(PaymentStatus.OVERDUE));
    }

    private LocalDateTime nullToNow(LocalDateTime value) {
        return value == null ? LocalDateTime.now() : value;
    }

    private int priorityRank(AdminTaskPriority priority) {
        return switch (priority) {
            case URGENT -> 4;
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
        };
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
