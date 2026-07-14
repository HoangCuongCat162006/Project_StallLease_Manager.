package com.stalllease.manager.contract.service;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.contract.dto.LeaseContractCreateRequest;
import com.stalllease.manager.contract.dto.LeaseContractRenewRequest;
import com.stalllease.manager.contract.dto.LeaseContractResponse;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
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

    public LeaseContractService(
            LeaseContractRepository leaseContractRepository,
            LeaseApplicationRepository leaseApplicationRepository,
            TenantProfileRepository tenantProfileRepository,
            UserRepository userRepository
    ) {
        this.leaseContractRepository = leaseContractRepository;
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.userRepository = userRepository;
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

    @Transactional(readOnly = true)
    public ContractFile getMyContractFile(String email, Long contractId) {
        TenantProfile profile = getTenantProfile(email);
        LeaseContract contract = leaseContractRepository.findByIdAndTenantProfile(contractId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hợp đồng"));
        String fileName = "hop-dong-" + sanitizeFilePart(contract.getContractNumber()) + ".html";
        return new ContractFile(fileName, renderContractHtml(contract).getBytes(StandardCharsets.UTF_8));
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

    private String renderContractHtml(LeaseContract contract) {
        return """
                <!doctype html>
                <html lang="vi">
                <head>
                  <meta charset="utf-8" />
                  <title>Hợp đồng thuê gian hàng %s</title>
                  <style>
                    body { font-family: Arial, sans-serif; color: #24221f; line-height: 1.6; padding: 32px; }
                    h1 { color: #14795d; margin-bottom: 4px; }
                    h2 { margin-top: 28px; color: #171717; }
                    .meta { color: #706a5e; margin-bottom: 24px; }
                    .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin: 18px 0; }
                    .box { border: 1px solid #e2dac8; border-radius: 8px; padding: 14px; background: #fbfaf6; }
                    .box span { display: block; color: #706a5e; font-size: 12px; text-transform: uppercase; }
                    .box strong { display: block; margin-top: 4px; font-size: 16px; }
                    .terms { white-space: pre-wrap; border: 1px solid #e2dac8; border-radius: 8px; padding: 16px; background: #f6f2e9; }
                    .signatures { display: grid; grid-template-columns: 1fr 1fr; gap: 36px; margin-top: 48px; text-align: center; }
                    .signature-box { min-height: 120px; border-top: 1px solid #706a5e; padding-top: 10px; }
                  </style>
                </head>
                <body>
                  <h1>HỢP ĐỒNG THUÊ GIAN HÀNG</h1>
                  <p class="meta">Số hợp đồng: <strong>%s</strong> · Trạng thái: <strong>%s</strong></p>
                  <div class="grid">
                    <div class="box"><span>Khách thuê</span><strong>%s</strong><p>%s</p></div>
                    <div class="box"><span>Gian hàng</span><strong>%s - %s</strong><p>%s</p></div>
                    <div class="box"><span>Thời hạn</span><strong>%s - %s</strong></div>
                    <div class="box"><span>Giá thuê tháng</span><strong>%s</strong></div>
                    <div class="box"><span>Tiền cọc</span><strong>%s</strong></div>
                    <div class="box"><span>Người tạo</span><strong>%s</strong></div>
                  </div>
                  <h2>Điều khoản chính</h2>
                  <div class="terms">%s</div>
                  <div class="signatures">
                    <div class="signature-box"><strong>Đại diện bên cho thuê</strong></div>
                    <div class="signature-box"><strong>Đại diện bên thuê</strong></div>
                  </div>
                </body>
                </html>
                """.formatted(
                escape(contract.getContractNumber()),
                escape(contract.getContractNumber()),
                contract.getStatus().name(),
                escape(contract.getTenantProfile().getDisplayName()),
                escape(nullToEmpty(contract.getTenantProfile().getUser().getEmail())),
                escape(contract.getStall().getCode()),
                escape(contract.getStall().getName()),
                escape(contract.getStall().getArea().getName()),
                DISPLAY_DATE.format(contract.getStartDate()),
                DISPLAY_DATE.format(contract.getEndDate()),
                formatVnd(contract.getMonthlyRent()),
                formatVnd(contract.getDepositAmount()),
                escape(contract.getCreatedBy().getFullName()),
                escape(contract.getTerms())
        );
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

    private String escape(String value) {
        return nullToEmpty(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public record ContractFile(String fileName, byte[] content) {
    }
}
