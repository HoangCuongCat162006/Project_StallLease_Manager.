package com.stalllease.manager.payment.vnpay;

import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.payment.entity.PaymentMethod;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VnPayPaymentService {

    private static final DateTimeFormatter VNPAY_DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final VnPayProperties properties;
    private final TenantProfileRepository tenantProfileRepository;
    private final LeaseApplicationRepository leaseApplicationRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    public VnPayPaymentService(
            VnPayProperties properties,
            TenantProfileRepository tenantProfileRepository,
            LeaseApplicationRepository leaseApplicationRepository,
            PaymentTransactionRepository paymentTransactionRepository
    ) {
        this.properties = properties;
        this.tenantProfileRepository = tenantProfileRepository;
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
    }

    @Transactional
    public VnPayPaymentResponse createDepositPayment(
            String email,
            Long applicationId,
            VnPayCreateRequest request,
            String ipAddress
    ) {
        ensureConfigured();
        TenantProfile profile = getTenantProfile(email);
        LeaseApplication application = leaseApplicationRepository.findByIdAndTenantProfile(applicationId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn thuê"));
        if (application.getStatus() != LeaseApplicationStatus.DEPOSIT_PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn thuê chưa ở trạng thái chờ đặt cọc");
        }
        PaymentTransaction payment = paymentTransactionRepository
                .findFirstByLeaseApplicationAndTypeOrderByCreatedAtDesc(application, PaymentType.DEPOSIT)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy yêu cầu đặt cọc"));
        validatePayable(payment);
        return createPayment(payment, request, ipAddress, "Deposit for application " + applicationId);
    }

    @Transactional
    public VnPayPaymentResponse createInvoicePayment(
            String email,
            Long invoiceId,
            VnPayCreateRequest request,
            String ipAddress
    ) {
        ensureConfigured();
        TenantProfile profile = getTenantProfile(email);
        PaymentTransaction invoice = paymentTransactionRepository
                .findByIdAndLeaseContractTenantProfile(invoiceId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn"));
        if (invoice.getType() != PaymentType.MONTHLY_RENT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giao dịch không phải hóa đơn tiền thuê");
        }
        validatePayable(invoice);
        return createPayment(invoice, request, ipAddress, "Rent invoice " + invoice.getBillingPeriod());
    }

    @Transactional
    public VnPayCallbackResult processCallback(Map<String, String> rawParameters) {
        if (!properties.configured()) {
            return failure("99", "VNPay is not configured", rawParameters.get("vnp_TxnRef"));
        }

        String transactionReference = rawParameters.get("vnp_TxnRef");
        String secureHash = rawParameters.get("vnp_SecureHash");
        if (secureHash == null || !secureEquals(secureHash, sign(callbackParameters(rawParameters)))) {
            return failure("97", "Invalid signature", transactionReference);
        }
        if (!properties.tmnCode().equals(rawParameters.get("vnp_TmnCode"))) {
            return failure("97", "Invalid merchant code", transactionReference);
        }

        PaymentTransaction payment = paymentTransactionRepository.findByTransactionCode(transactionReference)
                .orElse(null);
        if (payment == null) {
            return failure("01", "Order not found", transactionReference);
        }
        if (!amountMatches(payment.getAmount(), rawParameters.get("vnp_Amount"))) {
            return result("04", "Invalid amount", false, payment);
        }
        if (payment.getStatus() == PaymentStatus.PAID) {
            return result("02", "Order already confirmed", true, payment);
        }

        String responseCode = rawParameters.get("vnp_ResponseCode");
        String transactionStatus = rawParameters.get("vnp_TransactionStatus");
        payment.setProviderResponseCode(responseCode);
        payment.setProviderTransactionCode(rawParameters.get("vnp_TransactionNo"));

        boolean successful = "00".equals(responseCode) && "00".equals(transactionStatus);
        if (successful) {
            payment.setStatus(PaymentStatus.PAID);
            payment.setPaymentMethod(PaymentMethod.VNPAY);
            payment.setPaidAt(LocalDateTime.now());
            if (payment.getType() == PaymentType.DEPOSIT) {
                payment.getLeaseApplication().setStatus(LeaseApplicationStatus.DEPOSIT_PAID);
                payment.getLeaseApplication().getStall().setStatus(StallStatus.RESERVED);
            }
        }
        return result("00", successful ? "Confirm Success" : "Payment failed", successful, payment);
    }

    public String sign(Map<String, String> parameters) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            hmac.init(new SecretKeySpec(properties.hashSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] digest = hmac.doFinal(canonicalData(parameters).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hex.append(String.format("%02x", value & 0xff));
            }
            return hex.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Không thể ký yêu cầu VNPay", exception);
        }
    }

    private VnPayPaymentResponse createPayment(
            PaymentTransaction payment,
            VnPayCreateRequest request,
            String ipAddress,
            String orderInfo
    ) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(properties.expiryMinutes());
        if (payment.getTransactionCode() == null || payment.getTransactionCode().isBlank()) {
            payment.setTransactionCode("VNP-" + payment.getId() + "-" + now.format(VNPAY_DATE));
        }
        payment.setPaymentInitiatedAt(now);

        Map<String, String> parameters = new TreeMap<>();
        parameters.put("vnp_Version", "2.1.0");
        parameters.put("vnp_Command", "pay");
        parameters.put("vnp_TmnCode", properties.tmnCode());
        parameters.put("vnp_Amount", toVnPayAmount(payment.getAmount()));
        parameters.put("vnp_CurrCode", "VND");
        parameters.put("vnp_TxnRef", payment.getTransactionCode());
        parameters.put("vnp_OrderInfo", orderInfo);
        parameters.put("vnp_OrderType", "other");
        parameters.put("vnp_Locale", request == null || !"en".equals(request.locale()) ? "vn" : "en");
        parameters.put("vnp_ReturnUrl", properties.returnUrl());
        parameters.put("vnp_IpAddr", normalizeIp(ipAddress));
        parameters.put("vnp_CreateDate", now.format(VNPAY_DATE));
        parameters.put("vnp_ExpireDate", expiresAt.format(VNPAY_DATE));
        if (request != null && request.bankCode() != null && !request.bankCode().isBlank()) {
            parameters.put("vnp_BankCode", request.bankCode().trim().toUpperCase());
        }

        String signature = sign(parameters);
        String paymentUrl = properties.paymentUrl() + "?" + canonicalData(parameters)
                + "&vnp_SecureHash=" + signature;
        return new VnPayPaymentResponse(
                paymentUrl,
                payment.getTransactionCode(),
                expiresAt,
                properties.paymentUrl().contains("sandbox.vnpayment.vn"),
                "Chuyển hướng sang cổng thanh toán VNPay"
        );
    }

    private void validatePayable(PaymentTransaction payment) {
        if (payment.getStatus() == PaymentStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giao dịch đã được thanh toán");
        }
        if (payment.getStatus() == PaymentStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giao dịch đã bị hủy");
        }
        if (payment.getDueAt() != null && payment.getDueAt().isBefore(LocalDateTime.now())) {
            payment.setStatus(PaymentStatus.OVERDUE);
            if (payment.getType() == PaymentType.DEPOSIT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yêu cầu đặt cọc đã quá hạn");
            }
        }
    }

    private void ensureConfigured() {
        if (!properties.configured()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "VNPay chưa được cấu hình. Bạn vẫn có thể dùng nút thanh toán mock để kiểm thử."
            );
        }
    }

    private TenantProfile getTenantProfile(String email) {
        return tenantProfileRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ thuê"));
    }

    private Map<String, String> callbackParameters(Map<String, String> rawParameters) {
        return rawParameters.entrySet().stream()
                .filter(entry -> !"vnp_SecureHash".equals(entry.getKey()))
                .filter(entry -> !"vnp_SecureHashType".equals(entry.getKey()))
                .filter(entry -> entry.getValue() != null && !entry.getValue().isBlank())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (left, right) -> right, TreeMap::new));
    }

    private String canonicalData(Map<String, String> parameters) {
        return parameters.entrySet().stream()
                .filter(entry -> entry.getValue() != null && !entry.getValue().isBlank())
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                .collect(Collectors.joining("&"));
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String toVnPayAmount(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.UNNECESSARY)
                .toPlainString();
    }

    private boolean amountMatches(BigDecimal expected, String actual) {
        if (actual == null || !actual.matches("\\d+")) {
            return false;
        }
        return toVnPayAmount(expected).equals(actual);
    }

    private boolean secureEquals(String first, String second) {
        return MessageDigest.isEqual(
                first.toLowerCase().getBytes(StandardCharsets.US_ASCII),
                second.toLowerCase().getBytes(StandardCharsets.US_ASCII)
        );
    }

    private String normalizeIp(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank()) {
            return "127.0.0.1";
        }
        String first = ipAddress.split(",")[0].trim();
        return first.length() <= 45 ? first : first.substring(0, 45);
    }

    private VnPayCallbackResult failure(String code, String message, String transactionReference) {
        return new VnPayCallbackResult(code, message, false, transactionReference, null, null);
    }

    private VnPayCallbackResult result(String code, String message, boolean successful, PaymentTransaction payment) {
        return new VnPayCallbackResult(
                code,
                message,
                successful,
                payment.getTransactionCode(),
                payment.getType(),
                payment.getId()
        );
    }
}
