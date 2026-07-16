package com.stalllease.manager.billing.service;

import com.stalllease.manager.billing.dto.MockRentPaymentRequest;
import com.stalllease.manager.billing.dto.MonthlyRevenueSummary;
import com.stalllease.manager.billing.dto.RentInvoiceCreateRequest;
import com.stalllease.manager.billing.dto.RentInvoiceCancelRequest;
import com.stalllease.manager.billing.dto.RentInvoiceResponse;
import com.stalllease.manager.billing.dto.RevenueReportResponse;
import com.stalllease.manager.common.pdf.BusinessPdfService;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.payment.entity.PaymentMethod;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RentInvoiceService {

    private static final DateTimeFormatter TRANSACTION_DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final LeaseContractRepository leaseContractRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final BusinessPdfService businessPdfService;

    public RentInvoiceService(
            LeaseContractRepository leaseContractRepository,
            PaymentTransactionRepository paymentTransactionRepository,
            TenantProfileRepository tenantProfileRepository,
            BusinessPdfService businessPdfService
    ) {
        this.leaseContractRepository = leaseContractRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.businessPdfService = businessPdfService;
    }

    @Transactional
    public List<RentInvoiceResponse> findAdminInvoices(PaymentStatus status, String billingPeriod) {
        markOverdueInvoices();
        String normalizedPeriod = normalizeOptionalPeriod(billingPeriod);
        return paymentTransactionRepository.findByTypeOrderByDueAtDescCreatedAtDesc(PaymentType.MONTHLY_RENT).stream()
                .filter(invoice -> status == null || invoice.getStatus() == status)
                .filter(invoice -> normalizedPeriod == null || normalizedPeriod.equals(invoice.getBillingPeriod()))
                .map(RentInvoiceResponse::from)
                .toList();
    }

    @Transactional
    public RevenueReportResponse revenueReport(String fromPeriod, String toPeriod) {
        markOverdueInvoices();
        YearMonth to = resolveOptionalPeriod(toPeriod, YearMonth.now());
        YearMonth from = resolveOptionalPeriod(fromPeriod, to.minusMonths(5));
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kỳ bắt đầu không được sau kỳ kết thúc");
        }

        List<PaymentTransaction> invoices = paymentTransactionRepository
                .findByTypeOrderByDueAtDescCreatedAtDesc(PaymentType.MONTHLY_RENT)
                .stream()
                .filter(invoice -> invoice.getBillingPeriod() != null)
                .filter(invoice -> {
                    YearMonth period = resolvePeriod(invoice.getBillingPeriod());
                    return !period.isBefore(from) && !period.isAfter(to);
                })
                .filter(invoice -> invoice.getStatus() != PaymentStatus.CANCELLED)
                .toList();

        List<MonthlyRevenueSummary> months = new ArrayList<>();
        YearMonth cursor = from;
        while (!cursor.isAfter(to)) {
            String period = cursor.toString();
            List<PaymentTransaction> periodInvoices = invoices.stream()
                    .filter(invoice -> period.equals(invoice.getBillingPeriod()))
                    .toList();
            months.add(toMonthlySummary(period, periodInvoices));
            cursor = cursor.plusMonths(1);
        }

        return toRevenueReport(from, to, months);
    }

    @Transactional
    public String exportAdminInvoicesCsv(PaymentStatus status, String billingPeriod) {
        List<RentInvoiceResponse> invoices = findAdminInvoices(status, billingPeriod);
        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("Ma hoa don,Ky hoa don,Trang thai,Khach thue,Email,Gian hang,Khu,Hop dong,So tien,Han thanh toan,Ngay thanh toan,Phuong thuc,Ma giao dich,Ngay huy,Ly do huy,Ghi chu\n");
        invoices.forEach(invoice -> csv.append(csv(invoice.id()))
                .append(',')
                .append(csv(invoice.billingPeriod()))
                .append(',')
                .append(csv(invoice.status()))
                .append(',')
                .append(csv(invoice.tenantDisplayName()))
                .append(',')
                .append(csv(invoice.tenantEmail()))
                .append(',')
                .append(csv(invoice.stallCode() + " - " + invoice.stallName()))
                .append(',')
                .append(csv(invoice.areaName()))
                .append(',')
                .append(csv(invoice.contractNumber()))
                .append(',')
                .append(csv(invoice.amount()))
                .append(',')
                .append(csv(invoice.dueAt()))
                .append(',')
                .append(csv(invoice.paidAt()))
                .append(',')
                .append(csv(invoice.paymentMethod()))
                .append(',')
                .append(csv(invoice.transactionCode()))
                .append(',')
                .append(csv(invoice.cancelledAt()))
                .append(',')
                .append(csv(invoice.cancellationReason()))
                .append(',')
                .append(csv(invoice.note()))
                .append('\n'));
        return csv.toString();
    }

    @Transactional
    public List<RentInvoiceResponse> findMyInvoices(String email) {
        markOverdueInvoices();
        TenantProfile profile = getTenantProfile(email);
        return paymentTransactionRepository
                .findByLeaseContractTenantProfileAndTypeOrderByDueAtDescCreatedAtDesc(profile, PaymentType.MONTHLY_RENT)
                .stream()
                .map(RentInvoiceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public InvoiceFile getMyInvoiceFile(String email, Long invoiceId) {
        TenantProfile profile = getTenantProfile(email);
        PaymentTransaction invoice = paymentTransactionRepository.findByIdAndLeaseContractTenantProfile(invoiceId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn"));
        if (invoice.getType() != PaymentType.MONTHLY_RENT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giao dịch không phải hóa đơn tiền thuê");
        }
        String fileName = "hoa-don-" + invoice.getBillingPeriod() + "-" + invoice.getId() + ".pdf";
        return new InvoiceFile(fileName, businessPdfService.invoice(invoice));
    }

    @Transactional
    public RentInvoiceResponse createForContract(Long contractId, RentInvoiceCreateRequest request) {
        LeaseContract contract = leaseContractRepository.findById(contractId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hợp đồng"));
        if (contract.getStatus() != ContractStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ tạo hóa đơn cho hợp đồng đang hiệu lực");
        }

        YearMonth period = resolvePeriod(request == null ? null : request.billingPeriod());
        String billingPeriod = period.toString();
        if (paymentTransactionRepository.existsByLeaseContractAndTypeAndBillingPeriod(
                contract,
                PaymentType.MONTHLY_RENT,
                billingPeriod
        )) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hợp đồng đã có hóa đơn cho kỳ này");
        }

        LocalDate dueDate = request == null ? null : request.dueDate();
        String note = request == null ? null : request.note();
        PaymentTransaction invoice = createInvoice(contract, period, dueDate, note);
        return RentInvoiceResponse.from(invoice);
    }

    @Transactional
    public RentInvoiceResponse cancelInvoice(Long invoiceId, RentInvoiceCancelRequest request) {
        PaymentTransaction invoice = paymentTransactionRepository.findById(invoiceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn"));
        if (invoice.getType() != PaymentType.MONTHLY_RENT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giao dịch không phải hóa đơn tiền thuê");
        }
        if (invoice.getStatus() == PaymentStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể hủy hóa đơn đã thanh toán");
        }
        if (invoice.getStatus() == PaymentStatus.CANCELLED) {
            return RentInvoiceResponse.from(invoice);
        }

        invoice.setStatus(PaymentStatus.CANCELLED);
        invoice.setCancelledAt(LocalDateTime.now());
        invoice.setCancellationReason(request.reason().trim());
        return RentInvoiceResponse.from(invoice);
    }

    @Transactional
    public List<RentInvoiceResponse> generateCurrentMonthForActiveContracts() {
        YearMonth period = YearMonth.now();
        return leaseContractRepository.findByStatusOrderByCreatedAtDesc(ContractStatus.ACTIVE).stream()
                .filter(contract -> !paymentTransactionRepository.existsByLeaseContractAndTypeAndBillingPeriod(
                        contract,
                        PaymentType.MONTHLY_RENT,
                        period.toString()
                ))
                .map(contract -> createInvoice(contract, period, null, null))
                .map(RentInvoiceResponse::from)
                .toList();
    }

    @Transactional
    public RentInvoiceResponse payMyInvoice(String email, Long invoiceId, MockRentPaymentRequest request) {
        TenantProfile profile = getTenantProfile(email);
        PaymentTransaction invoice = paymentTransactionRepository.findByIdAndLeaseContractTenantProfile(invoiceId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn"));

        if (invoice.getType() != PaymentType.MONTHLY_RENT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hóa đơn không phải tiền thuê tháng");
        }
        if (invoice.getStatus() == PaymentStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hóa đơn đã được thanh toán");
        }
        if (invoice.getStatus() == PaymentStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hóa đơn đã bị hủy");
        }

        invoice.setStatus(PaymentStatus.PAID);
        invoice.setPaymentMethod(PaymentMethod.MOCK);
        invoice.setPaidAt(LocalDateTime.now());
        invoice.setTransactionCode("RENT-" + LocalDateTime.now().format(TRANSACTION_DATE) + "-" + invoice.getId());
        invoice.setNote(appendPaymentNote(invoice.getNote(), request));

        return RentInvoiceResponse.from(invoice);
    }

    private PaymentTransaction createInvoice(
            LeaseContract contract,
            YearMonth period,
            LocalDate dueDate,
            String note
    ) {
        LocalDateTime dueAt = resolveDueAt(period, dueDate);
        String invoiceNote = blankToDefault(note, "Hóa đơn tiền thuê tháng " + period);
        return paymentTransactionRepository.save(new PaymentTransaction(
                contract.getLeaseApplication(),
                contract,
                PaymentType.MONTHLY_RENT,
                contract.getMonthlyRent(),
                period.toString(),
                dueAt,
                invoiceNote
        ));
    }

    private void markOverdueInvoices() {
        paymentTransactionRepository.findByTypeAndStatusAndDueAtBefore(
                PaymentType.MONTHLY_RENT,
                PaymentStatus.UNPAID,
                LocalDateTime.now()
        ).forEach(invoice -> invoice.setStatus(PaymentStatus.OVERDUE));
    }

    private TenantProfile getTenantProfile(String email) {
        return tenantProfileRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ thuê"));
    }

    private YearMonth resolvePeriod(String billingPeriod) {
        String value = blankToDefault(billingPeriod, YearMonth.now().toString());
        try {
            return YearMonth.parse(value);
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kỳ hóa đơn cần có dạng yyyy-MM");
        }
    }

    private YearMonth resolveOptionalPeriod(String billingPeriod, YearMonth fallback) {
        if (billingPeriod == null || billingPeriod.isBlank()) {
            return fallback;
        }
        return resolvePeriod(billingPeriod);
    }

    private String normalizeOptionalPeriod(String billingPeriod) {
        if (billingPeriod == null || billingPeriod.isBlank()) {
            return null;
        }
        return resolvePeriod(billingPeriod).toString();
    }

    private LocalDateTime resolveDueAt(YearMonth period, LocalDate dueDate) {
        LocalDate resolvedDueDate = dueDate == null ? period.atDay(5) : dueDate;
        return resolvedDueDate.atTime(23, 59);
    }

    private String appendPaymentNote(String currentNote, MockRentPaymentRequest request) {
        String payerName = request == null ? null : request.payerName();
        String note = request == null ? null : request.note();
        String paymentNote = "Thanh toán demo"
                + (payerName == null || payerName.isBlank() ? "" : " bởi " + payerName.trim())
                + (note == null || note.isBlank() ? "" : ": " + note.trim());
        if (currentNote == null || currentNote.isBlank()) {
            return paymentNote;
        }
        return currentNote + "\n" + paymentNote;
    }

    private String blankToDefault(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }

    private MonthlyRevenueSummary toMonthlySummary(String billingPeriod, List<PaymentTransaction> invoices) {
        long paidInvoices = invoices.stream().filter(invoice -> invoice.getStatus() == PaymentStatus.PAID).count();
        long unpaidInvoices = invoices.stream().filter(invoice -> invoice.getStatus() == PaymentStatus.UNPAID).count();
        long overdueInvoices = invoices.stream().filter(invoice -> invoice.getStatus() == PaymentStatus.OVERDUE).count();
        BigDecimal billedAmount = sumAmounts(invoices);
        BigDecimal paidAmount = sumAmounts(invoices.stream()
                .filter(invoice -> invoice.getStatus() == PaymentStatus.PAID)
                .toList());
        BigDecimal outstandingAmount = sumAmounts(invoices.stream()
                .filter(invoice -> invoice.getStatus() == PaymentStatus.UNPAID || invoice.getStatus() == PaymentStatus.OVERDUE)
                .toList());
        return new MonthlyRevenueSummary(
                billingPeriod,
                invoices.size(),
                paidInvoices,
                unpaidInvoices,
                overdueInvoices,
                billedAmount,
                paidAmount,
                outstandingAmount
        );
    }

    private RevenueReportResponse toRevenueReport(
            YearMonth from,
            YearMonth to,
            List<MonthlyRevenueSummary> months
    ) {
        long invoiceCount = months.stream().mapToLong(MonthlyRevenueSummary::invoiceCount).sum();
        long paidInvoices = months.stream().mapToLong(MonthlyRevenueSummary::paidInvoices).sum();
        long unpaidInvoices = months.stream().mapToLong(MonthlyRevenueSummary::unpaidInvoices).sum();
        long overdueInvoices = months.stream().mapToLong(MonthlyRevenueSummary::overdueInvoices).sum();
        BigDecimal billedAmount = months.stream()
                .map(MonthlyRevenueSummary::billedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidAmount = months.stream()
                .map(MonthlyRevenueSummary::paidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outstandingAmount = months.stream()
                .map(MonthlyRevenueSummary::outstandingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal collectionRate = billedAmount.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : paidAmount.multiply(BigDecimal.valueOf(100)).divide(billedAmount, 2, RoundingMode.HALF_UP);
        return new RevenueReportResponse(
                from.toString(),
                to.toString(),
                invoiceCount,
                paidInvoices,
                unpaidInvoices,
                overdueInvoices,
                billedAmount,
                paidAmount,
                outstandingAmount,
                collectionRate,
                months
        );
    }

    private BigDecimal sumAmounts(List<PaymentTransaction> invoices) {
        return invoices.stream()
                .map(PaymentTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String csv(Object value) {
        String text = value == null ? "" : value.toString();
        String escaped = text.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ");
        return "\"" + escaped + "\"";
    }

    public record InvoiceFile(String fileName, byte[] content) {
    }
}
