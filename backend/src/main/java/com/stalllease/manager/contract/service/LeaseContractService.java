package com.stalllease.manager.contract.service;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.common.pdf.BusinessPdfService;
import com.stalllease.manager.contract.dto.LeaseContractCreateRequest;
import com.stalllease.manager.contract.dto.LeaseContractRenewRequest;
import com.stalllease.manager.contract.dto.LeaseContractResponse;
import com.stalllease.manager.contract.dto.LeaseContractTerminateRequest;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LeaseContractService {

    private static final DateTimeFormatter CONTRACT_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat VND_FORMATTER = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    private final LeaseContractRepository leaseContractRepository;
    private final LeaseApplicationRepository leaseApplicationRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final UserRepository userRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final BusinessPdfService businessPdfService;

    public LeaseContractService(
            LeaseContractRepository leaseContractRepository,
            LeaseApplicationRepository leaseApplicationRepository,
            TenantProfileRepository tenantProfileRepository,
            UserRepository userRepository,
            PaymentTransactionRepository paymentTransactionRepository,
            BusinessPdfService businessPdfService
    ) {
        this.leaseContractRepository = leaseContractRepository;
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.userRepository = userRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.businessPdfService = businessPdfService;
    }

    @Transactional
    public List<LeaseContractResponse> findAdminContracts(ContractStatus status, Integer expiringWithinDays) {
        markExpiredContracts();
        List<LeaseContract> contracts;
        if (expiringWithinDays != null) {
            int days = Math.max(1, Math.min(expiringWithinDays, 365));
            LocalDate today = LocalDate.now();
            contracts = leaseContractRepository.findByStatusAndEndDateBetweenOrderByEndDateAsc(
                    ContractStatus.ACTIVE,
                    today,
                    today.plusDays(days)
            );
        } else {
            contracts = status == null
                    ? leaseContractRepository.findAllByOrderByCreatedAtDesc()
                    : leaseContractRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        return contracts.stream()
                .map(LeaseContractResponse::from)
                .toList();
    }

    @Transactional
    public List<LeaseContractResponse> findMyContracts(String email) {
        markExpiredContracts();
        TenantProfile profile = getTenantProfile(email);
        return leaseContractRepository.findByTenantProfileOrderByCreatedAtDesc(profile).stream()
                .map(LeaseContractResponse::from)
                .toList();
    }

    @Transactional
    public LeaseContractResponse createFromApplication(
            Long applicationId,
            String staffEmail,
            LeaseContractCreateRequest request
    ) {
        LeaseApplication application = leaseApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn thuê"));
        AppUser staff = userRepository.findByEmailIgnoreCase(staffEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản tạo hợp đồng"));

        if (application.getStatus() != LeaseApplicationStatus.DEPOSIT_PAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ tạo hợp đồng cho đơn đã đặt cọc");
        }
        if (leaseContractRepository.existsByLeaseApplication(application)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn thuê này đã có hợp đồng");
        }

        String terms = blankToDefault(request.terms(), defaultTerms(application));
        LeaseContract contract = leaseContractRepository.save(new LeaseContract(
                application,
                application.getTenantProfile(),
                application.getStall(),
                buildContractNumber(application),
                ContractStatus.ACTIVE,
                application.getStartDate(),
                application.getEndDate(),
                application.getStall().getDepositAmount(),
                application.getStall().getMonthlyPrice(),
                terms,
                staff,
                LocalDateTime.now()
        ));
        application.getStall().setStatus(StallStatus.OCCUPIED);
        return LeaseContractResponse.from(contract);
    }

    @Transactional
    public LeaseContractResponse renewContract(Long contractId, String staffEmail, LeaseContractRenewRequest request) {
        LeaseContract contract = leaseContractRepository.findById(contractId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hợp đồng"));
        AppUser staff = userRepository.findByEmailIgnoreCase(staffEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản gia hạn"));

        if (contract.getStatus() == ContractStatus.TERMINATED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể gia hạn hợp đồng đã chấm dứt");
        }
        if (!request.newEndDate().isAfter(contract.getEndDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ngày kết thúc mới phải sau ngày kết thúc hiện tại");
        }

        LocalDate oldEndDate = contract.getEndDate();
        BigDecimal oldMonthlyRent = contract.getMonthlyRent();
        BigDecimal nextMonthlyRent = request.monthlyRent() == null ? oldMonthlyRent : request.monthlyRent();

        contract.setEndDate(request.newEndDate());
        contract.setMonthlyRent(nextMonthlyRent);
        contract.setStatus(ContractStatus.ACTIVE);
        contract.getStall().setStatus(StallStatus.OCCUPIED);
        contract.setTerms(appendRenewalTerms(
                contract.getTerms(),
                request.terms(),
                staff,
                oldEndDate,
                request.newEndDate(),
                oldMonthlyRent,
                nextMonthlyRent
        ));
        return LeaseContractResponse.from(contract);
    }

    @Transactional
    public LeaseContractResponse terminateContract(
            Long contractId,
            String staffEmail,
            LeaseContractTerminateRequest request
    ) {
        LeaseContract contract = leaseContractRepository.findById(contractId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hợp đồng"));
        AppUser staff = userRepository.findByEmailIgnoreCase(staffEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản xử lý"));

        if (contract.getStatus() != ContractStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ chấm dứt hợp đồng đang hiệu lực");
        }

        String reason = request.reason().trim();
        LocalDateTime terminatedAt = LocalDateTime.now();
        contract.setStatus(ContractStatus.TERMINATED);
        contract.setTerminatedAt(terminatedAt);
        contract.setTerminationReason(reason);
        contract.setTerminatedBy(staff);
        contract.getStall().setStatus(StallStatus.AVAILABLE);
        contract.setTerms(appendTerminationTerms(contract.getTerms(), reason, staff));

        paymentTransactionRepository.findByLeaseContractAndTypeOrderByDueAtDescCreatedAtDesc(
                contract,
                PaymentType.MONTHLY_RENT
        ).stream()
                .filter(invoice -> invoice.getStatus() == PaymentStatus.UNPAID
                        || invoice.getStatus() == PaymentStatus.OVERDUE)
                .forEach(invoice -> {
                    invoice.setStatus(PaymentStatus.CANCELLED);
                    invoice.setCancelledAt(terminatedAt);
                    invoice.setCancellationReason("Hợp đồng " + contract.getContractNumber()
                            + " đã chấm dứt: " + reason);
                });

        return LeaseContractResponse.from(contract);
    }

    @Transactional(readOnly = true)
    public ContractFile getMyContractFile(String email, Long contractId) {
        TenantProfile profile = getTenantProfile(email);
        LeaseContract contract = leaseContractRepository.findByIdAndTenantProfile(contractId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hợp đồng"));
        String fileName = "hop-dong-" + sanitizeFilePart(contract.getContractNumber()) + ".pdf";
        return new ContractFile(fileName, businessPdfService.contract(contract));
    }

    private TenantProfile getTenantProfile(String email) {
        return tenantProfileRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ thuê"));
    }

    private String buildContractNumber(LeaseApplication application) {
        String date = LocalDate.now().format(CONTRACT_DATE);
        return "HD-" + date + "-" + String.format("%05d", application.getId());
    }

    private String defaultTerms(LeaseApplication application) {
        return """
                1. Bên thuê sử dụng gian hàng đúng ngành hàng đã đăng ký và tuân thủ nội quy vận hành của khu thương mại.
                2. Tiền cọc được dùng để giữ chỗ, bảo đảm thực hiện hợp đồng và được xử lý theo biên bản thanh lý.
                3. Phí thuê tháng thanh toán trước ngày 05 hằng tháng.
                4. Bên thuê không tự ý sang nhượng, thay đổi kết cấu hoặc mở rộng phạm vi sử dụng gian hàng.
                5. Hai bên phối hợp kiểm tra hiện trạng gian hàng trước khi bàn giao và khi kết thúc hợp đồng.
                """;
    }

    private void markExpiredContracts() {
        leaseContractRepository.findByStatusAndEndDateBeforeOrderByEndDateAsc(
                ContractStatus.ACTIVE,
                LocalDate.now()
        ).forEach(contract -> {
            contract.setStatus(ContractStatus.EXPIRED);
            contract.getStall().setStatus(StallStatus.AVAILABLE);
        });
    }

    private String appendRenewalTerms(
            String currentTerms,
            String renewalNote,
            AppUser staff,
            LocalDate oldEndDate,
            LocalDate newEndDate,
            BigDecimal oldMonthlyRent,
            BigDecimal newMonthlyRent
    ) {
        String note = blankToDefault(renewalNote, "Gia hạn hợp đồng theo thỏa thuận giữa hai bên.");
        String renewalBlock = """

                Phụ lục gia hạn ngày %s
                - Người xử lý: %s
                - Gia hạn từ ngày kết thúc cũ %s đến ngày kết thúc mới %s.
                - Giá thuê tháng: %s -> %s.
                - Ghi chú: %s
                """.formatted(
                DISPLAY_DATE.format(LocalDate.now()),
                staff.getFullName(),
                DISPLAY_DATE.format(oldEndDate),
                DISPLAY_DATE.format(newEndDate),
                formatVnd(oldMonthlyRent),
                formatVnd(newMonthlyRent),
                note
        );
        return nullToEmpty(currentTerms).isBlank()
                ? renewalBlock.trim()
                : currentTerms.stripTrailing() + renewalBlock;
    }

    private String appendTerminationTerms(String currentTerms, String reason, AppUser staff) {
        String terminationBlock = """

                Biên bản chấm dứt ngày %s
                - Người xử lý: %s
                - Lý do: %s
                - Các hóa đơn tiền thuê chưa thanh toán của hợp đồng đã được hủy.
                """.formatted(
                DISPLAY_DATE.format(LocalDate.now()),
                staff.getFullName(),
                reason
        );
        return nullToEmpty(currentTerms).isBlank()
                ? terminationBlock.trim()
                : currentTerms.stripTrailing() + terminationBlock;
    }

    private String formatVnd(BigDecimal value) {
        return VND_FORMATTER.format(value);
    }

    private String blankToDefault(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }

    private String sanitizeFilePart(String value) {
        return value.replaceAll("[^a-zA-Z0-9._-]", "-");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public record ContractFile(String fileName, byte[] content) {
    }
}
