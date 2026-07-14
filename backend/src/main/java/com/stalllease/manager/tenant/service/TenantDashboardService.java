package com.stalllease.manager.tenant.service;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.billing.dto.RentInvoiceResponse;
import com.stalllease.manager.contract.dto.LeaseContractResponse;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.notification.service.NotificationService;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.tenant.dto.TenantDashboardActionResponse;
import com.stalllease.manager.tenant.dto.TenantDashboardSummaryResponse;
import com.stalllease.manager.tenant.dto.TenantProfileResponse;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import com.stalllease.manager.tenant.repository.TenantDocumentRepository;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TenantDashboardService {

    private final UserRepository userRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final TenantDocumentRepository tenantDocumentRepository;
    private final LeaseApplicationRepository leaseApplicationRepository;
    private final LeaseContractRepository leaseContractRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final NotificationService notificationService;

    public TenantDashboardService(
            UserRepository userRepository,
            TenantProfileRepository tenantProfileRepository,
            TenantDocumentRepository tenantDocumentRepository,
            LeaseApplicationRepository leaseApplicationRepository,
            LeaseContractRepository leaseContractRepository,
            PaymentTransactionRepository paymentTransactionRepository,
            NotificationService notificationService
    ) {
        this.userRepository = userRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.tenantDocumentRepository = tenantDocumentRepository;
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.leaseContractRepository = leaseContractRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public TenantDashboardSummaryResponse summary(String email) {
        TenantProfile profile = getOrCreateProfile(email);
        List<LeaseContract> contracts = leaseContractRepository.findByTenantProfileOrderByCreatedAtDesc(profile);
        markExpiredContracts(contracts);

        List<PaymentTransaction> invoices = paymentTransactionRepository
                .findByLeaseContractTenantProfileAndTypeOrderByDueAtDescCreatedAtDesc(profile, PaymentType.MONTHLY_RENT);
        markOverdueInvoices(invoices);

        List<LeaseApplication> applications = leaseApplicationRepository.findByTenantProfileOrderByCreatedAtDesc(profile);
        long documentCount = tenantDocumentRepository.findByTenantProfileOrderByIdDesc(profile).size();
        long unreadNotifications = notificationService.unreadCount(email);

        long activeContracts = contracts.stream()
                .filter(contract -> contract.getStatus() == ContractStatus.ACTIVE)
                .count();
        long expiringContracts = contracts.stream()
                .filter(contract -> contract.getStatus() == ContractStatus.ACTIVE)
                .filter(contract -> !contract.getEndDate().isBefore(LocalDate.now()))
                .filter(contract -> !contract.getEndDate().isAfter(LocalDate.now().plusDays(30)))
                .count();
        long pendingApplications = applications.stream()
                .filter(application -> application.getStatus() == LeaseApplicationStatus.PENDING
                        || application.getStatus() == LeaseApplicationStatus.NEED_MORE_INFO)
                .count();
        long depositPendingApplications = applications.stream()
                .filter(application -> application.getStatus() == LeaseApplicationStatus.DEPOSIT_PENDING)
                .count();
        long unpaidInvoices = invoices.stream()
                .filter(invoice -> invoice.getStatus() == PaymentStatus.UNPAID)
                .count();
        long overdueInvoices = invoices.stream()
                .filter(invoice -> invoice.getStatus() == PaymentStatus.OVERDUE)
                .count();

        BigDecimal unpaidAmount = sumInvoices(invoices, PaymentStatus.UNPAID);
        BigDecimal overdueAmount = sumInvoices(invoices, PaymentStatus.OVERDUE);
        BigDecimal monthlyRentTotal = contracts.stream()
                .filter(contract -> contract.getStatus() == ContractStatus.ACTIVE)
                .map(LeaseContract::getMonthlyRent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LeaseContract currentContract = currentContract(contracts);
        PaymentTransaction nextInvoice = nextInvoice(invoices);
        List<TenantDashboardActionResponse> actions = buildActions(
                profile,
                documentCount,
                depositPendingApplications,
                nextInvoice,
                currentContract,
                unreadNotifications
        );

        return new TenantDashboardSummaryResponse(
                TenantProfileResponse.from(profile),
                documentCount,
                activeContracts,
                expiringContracts,
                pendingApplications,
                depositPendingApplications,
                unpaidInvoices,
                overdueInvoices,
                unpaidAmount,
                overdueAmount,
                monthlyRentTotal,
                unreadNotifications,
                currentContract == null ? null : LeaseContractResponse.from(currentContract),
                nextInvoice == null ? null : RentInvoiceResponse.from(nextInvoice),
                actions
        );
    }

    private TenantProfile getOrCreateProfile(String email) {
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
        return tenantProfileRepository.findByUser(user)
                .orElseGet(() -> tenantProfileRepository.save(new TenantProfile(user)));
    }

    private void markExpiredContracts(List<LeaseContract> contracts) {
        LocalDate today = LocalDate.now();
        contracts.stream()
                .filter(contract -> contract.getStatus() == ContractStatus.ACTIVE)
                .filter(contract -> contract.getEndDate().isBefore(today))
                .forEach(contract -> {
                    contract.setStatus(ContractStatus.EXPIRED);
                    contract.getStall().setStatus(StallStatus.AVAILABLE);
                });
    }

    private void markOverdueInvoices(List<PaymentTransaction> invoices) {
        LocalDateTime now = LocalDateTime.now();
        invoices.stream()
                .filter(invoice -> invoice.getStatus() == PaymentStatus.UNPAID)
                .filter(invoice -> invoice.getDueAt() != null && invoice.getDueAt().isBefore(now))
                .forEach(invoice -> invoice.setStatus(PaymentStatus.OVERDUE));
    }

    private BigDecimal sumInvoices(List<PaymentTransaction> invoices, PaymentStatus status) {
        return invoices.stream()
                .filter(invoice -> invoice.getStatus() == status)
                .map(PaymentTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private LeaseContract currentContract(List<LeaseContract> contracts) {
        return contracts.stream()
                .filter(contract -> contract.getStatus() == ContractStatus.ACTIVE)
                .min(Comparator.comparing(LeaseContract::getEndDate))
                .orElseGet(() -> contracts.stream().findFirst().orElse(null));
    }

    private PaymentTransaction nextInvoice(List<PaymentTransaction> invoices) {
        return invoices.stream()
                .filter(invoice -> invoice.getStatus() == PaymentStatus.UNPAID || invoice.getStatus() == PaymentStatus.OVERDUE)
                .min(Comparator.comparing(PaymentTransaction::getDueAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
    }

    private List<TenantDashboardActionResponse> buildActions(
            TenantProfile profile,
            long documentCount,
            long depositPendingApplications,
            PaymentTransaction nextInvoice,
            LeaseContract currentContract,
            long unreadNotifications
    ) {
        List<TenantDashboardActionResponse> actions = new ArrayList<>();

        if (profile.getVerificationStatus() == TenantVerificationStatus.DRAFT
                || profile.getVerificationStatus() == TenantVerificationStatus.NEED_MORE_INFO
                || profile.getVerificationStatus() == TenantVerificationStatus.REJECTED) {
            actions.add(new TenantDashboardActionResponse(
                    "PROFILE",
                    "WARNING",
                    "Hoàn thiện hồ sơ thuê",
                    "Cập nhật thông tin liên hệ, ngành hàng và thông tin pháp lý để staff xét duyệt nhanh hơn.",
                    "/tenant/profile",
                    null,
                    null
            ));
        }

        if (documentCount == 0) {
            actions.add(new TenantDashboardActionResponse(
                    "DOCUMENT",
                    "INFO",
                    "Tải giấy tờ hồ sơ",
                    "Bổ sung CCCD, đăng ký kinh doanh hoặc giấy phép ngành hàng để hồ sơ đáng tin cậy hơn.",
                    "/tenant/profile",
                    null,
                    null
            ));
        }

        if (depositPendingApplications > 0) {
            actions.add(new TenantDashboardActionResponse(
                    "DEPOSIT",
                    "WARNING",
                    "Có đơn thuê đang chờ đặt cọc",
                    "Thanh toán cọc demo để staff có thể tạo hợp đồng thuê gian hàng.",
                    "/tenant/applications/new",
                    null,
                    null
            ));
        }

        if (nextInvoice != null) {
            boolean overdue = nextInvoice.getStatus() == PaymentStatus.OVERDUE;
            actions.add(new TenantDashboardActionResponse(
                    "RENT",
                    overdue ? "DANGER" : "WARNING",
                    overdue ? "Hóa đơn tiền thuê quá hạn" : "Hóa đơn tiền thuê sắp đến hạn",
                    "Kỳ " + nextInvoice.getBillingPeriod() + " cần thanh toán để tránh gián đoạn hợp đồng.",
                    "/tenant/payments",
                    nextInvoice.getDueAt(),
                    nextInvoice.getAmount()
            ));
        }

        if (currentContract != null
                && currentContract.getStatus() == ContractStatus.ACTIVE
                && !currentContract.getEndDate().isBefore(LocalDate.now())
                && !currentContract.getEndDate().isAfter(LocalDate.now().plusDays(30))) {
            actions.add(new TenantDashboardActionResponse(
                    "CONTRACT",
                    "WARNING",
                    "Hợp đồng sắp hết hạn",
                    "Hợp đồng " + currentContract.getContractNumber() + " sắp hết hạn, hãy liên hệ staff để gia hạn.",
                    "/tenant/contracts",
                    currentContract.getEndDate().atStartOfDay(),
                    currentContract.getMonthlyRent()
            ));
        }

        if (unreadNotifications > 0) {
            actions.add(new TenantDashboardActionResponse(
                    "NOTIFICATION",
                    "INFO",
                    "Có thông báo chưa đọc",
                    "Bạn có " + unreadNotifications + " thông báo mới cần xem.",
                    "/tenant/notifications",
                    null,
                    null
            ));
        }

        return actions;
    }
}
