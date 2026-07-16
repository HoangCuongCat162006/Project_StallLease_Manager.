package com.stalllease.manager.lease.service;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.lease.dto.LeaseApplicationCreateRequest;
import com.stalllease.manager.lease.dto.LeaseApplicationResponse;
import com.stalllease.manager.lease.dto.LeaseApplicationReviewRequest;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.payment.dto.MockDepositPaymentRequest;
import com.stalllease.manager.payment.entity.PaymentMethod;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.repository.StallRepository;
import com.stalllease.manager.settings.service.SystemSettingService;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LeaseApplicationService {

    private static final List<LeaseApplicationStatus> ACTIVE_APPLICATION_STATUSES = List.of(
            LeaseApplicationStatus.PENDING,
            LeaseApplicationStatus.NEED_MORE_INFO,
            LeaseApplicationStatus.APPROVED,
            LeaseApplicationStatus.DEPOSIT_PENDING,
            LeaseApplicationStatus.DEPOSIT_PAID
    );

    private static final List<LeaseApplicationStatus> RESERVED_APPLICATION_STATUSES = List.of(
            LeaseApplicationStatus.APPROVED,
            LeaseApplicationStatus.DEPOSIT_PENDING,
            LeaseApplicationStatus.DEPOSIT_PAID
    );

    private final LeaseApplicationRepository leaseApplicationRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final UserRepository userRepository;
    private final StallRepository stallRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final SystemSettingService systemSettingService;

    public LeaseApplicationService(
            LeaseApplicationRepository leaseApplicationRepository,
            TenantProfileRepository tenantProfileRepository,
            UserRepository userRepository,
            StallRepository stallRepository,
            PaymentTransactionRepository paymentTransactionRepository,
            SystemSettingService systemSettingService
    ) {
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.userRepository = userRepository;
        this.stallRepository = stallRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.systemSettingService = systemSettingService;
    }

    @Transactional(readOnly = true)
    public List<LeaseApplicationResponse> findAdminApplications(LeaseApplicationStatus status) {
        List<LeaseApplication> applications = status == null
                ? leaseApplicationRepository.findAllByOrderByCreatedAtDesc()
                : leaseApplicationRepository.findByStatusOrderByCreatedAtDesc(status);
        return applications.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<LeaseApplicationResponse> findMyApplications(String email) {
        TenantProfile profile = getOrCreateProfile(email);
        return leaseApplicationRepository.findByTenantProfileOrderByCreatedAtDesc(profile).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public LeaseApplicationResponse create(String email, LeaseApplicationCreateRequest request) {
        if (!request.endDate().isAfter(request.startDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ngày kết thúc phải sau ngày bắt đầu thuê");
        }

        TenantProfile profile = getOrCreateProfile(email);
        Stall stall = stallRepository.findById(request.stallId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy gian hàng"));

        if (stall.getStatus() != StallStatus.AVAILABLE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gian hàng này chưa sẵn sàng để nhận đơn thuê mới");
        }

        boolean hasActiveApplication = leaseApplicationRepository.existsByTenantProfileAndStallAndStatusIn(
                profile,
                stall,
                ACTIVE_APPLICATION_STATUSES
        );
        if (hasActiveApplication) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bạn đã có đơn thuê đang xử lý cho gian hàng này");
        }

        LeaseApplication application = leaseApplicationRepository.save(new LeaseApplication(
                profile,
                stall,
                request.startDate(),
                request.endDate(),
                request.businessLine().trim(),
                blankToNull(request.note())
        ));
        return toResponse(application);
    }

    @Transactional
    public LeaseApplicationResponse review(Long id, String reviewerEmail, LeaseApplicationReviewRequest request) {
        LeaseApplication application = leaseApplicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn thuê"));
        AppUser reviewer = userRepository.findByEmailIgnoreCase(reviewerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản duyệt"));

        if (!List.of(
                LeaseApplicationStatus.APPROVED,
                LeaseApplicationStatus.NEED_MORE_INFO,
                LeaseApplicationStatus.REJECTED
        ).contains(request.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trạng thái duyệt đơn chưa hợp lệ");
        }

        if (application.getStatus() == LeaseApplicationStatus.DEPOSIT_PAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn đã đặt cọc, không thể đổi kết quả duyệt");
        }

        if (request.status() == LeaseApplicationStatus.APPROVED) {
            approveApplication(application);
            application.setStatus(LeaseApplicationStatus.DEPOSIT_PENDING);
            createOrRefreshDepositRequest(application);
        } else {
            cancelDepositRequest(application);
            releaseReservedStall(application);
            application.setStatus(request.status());
        }

        application.setReviewNote(blankToNull(request.reviewNote()));
        application.setReviewedBy(reviewer);
        application.setReviewedAt(LocalDateTime.now());
        return toResponse(application);
    }

    @Transactional
    public LeaseApplicationResponse payDeposit(
            String email,
            Long applicationId,
            MockDepositPaymentRequest request
    ) {
        TenantProfile profile = getOrCreateProfile(email);
        LeaseApplication application = leaseApplicationRepository.findByIdAndTenantProfile(applicationId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn thuê"));

        if (application.getStatus() != LeaseApplicationStatus.DEPOSIT_PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn thuê chưa ở trạng thái chờ đặt cọc");
        }

        PaymentTransaction payment = findDepositPayment(application);
        if (payment == null || payment.getStatus() != PaymentStatus.UNPAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tìm thấy yêu cầu đặt cọc cần thanh toán");
        }
        if (payment.getDueAt() != null && payment.getDueAt().isBefore(LocalDateTime.now())) {
            payment.setStatus(PaymentStatus.OVERDUE);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yêu cầu đặt cọc đã quá hạn");
        }

        payment.setStatus(PaymentStatus.PAID);
        payment.setPaymentMethod(PaymentMethod.MOCK);
        payment.setPaidAt(LocalDateTime.now());
        payment.setTransactionCode(generateMockTransactionCode(application.getId()));
        payment.setNote(paymentNote(request));

        application.setStatus(LeaseApplicationStatus.DEPOSIT_PAID);
        application.getStall().setStatus(StallStatus.RESERVED);
        return toResponse(application);
    }

    private void approveApplication(LeaseApplication application) {
        Stall stall = application.getStall();
        if (leaseApplicationRepository.existsByStallAndStatusInAndIdNot(
                stall,
                RESERVED_APPLICATION_STATUSES,
                application.getId()
        )) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gian hàng này đã có đơn thuê được giữ chỗ");
        }
        if (stall.getStatus() == StallStatus.OCCUPIED || stall.getStatus() == StallStatus.MAINTENANCE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gian hàng không còn ở trạng thái có thể giữ chỗ");
        }
        stall.setStatus(StallStatus.RESERVED);
    }

    private void createOrRefreshDepositRequest(LeaseApplication application) {
        PaymentTransaction payment = findDepositPayment(application);
        int holdDays = systemSettingService.getIntValue("deposit_hold_days", 7, 1, 30);
        LocalDateTime dueAt = LocalDateTime.now().plusDays(holdDays);
        String note = "Yêu cầu đặt cọc giữ chỗ sau khi hồ sơ thuê được duyệt";

        if (payment == null) {
            paymentTransactionRepository.save(new PaymentTransaction(
                    application,
                    PaymentType.DEPOSIT,
                    application.getStall().getDepositAmount(),
                    dueAt,
                    note
            ));
            return;
        }

        if (payment.getStatus() == PaymentStatus.PAID) {
            application.setStatus(LeaseApplicationStatus.DEPOSIT_PAID);
            return;
        }

        payment.setStatus(PaymentStatus.UNPAID);
        payment.setAmount(application.getStall().getDepositAmount());
        payment.setDueAt(dueAt);
        payment.setPaymentMethod(null);
        payment.setPaidAt(null);
        payment.setTransactionCode(null);
        payment.setNote(note);
    }

    private void cancelDepositRequest(LeaseApplication application) {
        PaymentTransaction payment = findDepositPayment(application);
        if (payment != null && payment.getStatus() == PaymentStatus.UNPAID) {
            payment.setStatus(PaymentStatus.CANCELLED);
            payment.setNote("Yêu cầu đặt cọc đã hủy do kết quả duyệt đơn thay đổi");
        }
    }

    private void releaseReservedStall(LeaseApplication application) {
        if (application.getStatus() != LeaseApplicationStatus.DEPOSIT_PENDING
                && application.getStatus() != LeaseApplicationStatus.APPROVED) {
            return;
        }
        Stall stall = application.getStall();
        boolean hasOtherReservedApplication = leaseApplicationRepository.existsByStallAndStatusInAndIdNot(
                stall,
                RESERVED_APPLICATION_STATUSES,
                application.getId()
        );
        if (!hasOtherReservedApplication && stall.getStatus() == StallStatus.RESERVED) {
            stall.setStatus(StallStatus.AVAILABLE);
        }
    }

    private LeaseApplicationResponse toResponse(LeaseApplication application) {
        return LeaseApplicationResponse.from(application, findDepositPayment(application));
    }

    private PaymentTransaction findDepositPayment(LeaseApplication application) {
        return paymentTransactionRepository
                .findFirstByLeaseApplicationAndTypeOrderByCreatedAtDesc(application, PaymentType.DEPOSIT)
                .orElse(null);
    }

    private String generateMockTransactionCode(Long applicationId) {
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "MOCK-" + applicationId + "-" + suffix;
    }

    private String paymentNote(MockDepositPaymentRequest request) {
        String payerName = blankToNull(request.payerName());
        String note = blankToNull(request.note());
        if (payerName == null && note == null) {
            return "Thanh toán cọc bằng cổng mock demo";
        }
        if (payerName == null) {
            return note;
        }
        if (note == null) {
            return "Người thanh toán: " + payerName;
        }
        return "Người thanh toán: " + payerName + ". " + note;
    }

    private TenantProfile getOrCreateProfile(String email) {
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
        return tenantProfileRepository.findByUser(user)
                .orElseGet(() -> tenantProfileRepository.save(new TenantProfile(user)));
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
