package com.stalllease.manager;

import static org.assertj.core.api.Assertions.assertThat;

import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.EmailVerificationChallengeResponse;
import com.stalllease.manager.auth.dto.EmailVerificationRequest;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.auth.dto.RegisterRequest;
import com.stalllease.manager.billing.dto.MockRentPaymentRequest;
import com.stalllease.manager.billing.dto.RentInvoiceCreateRequest;
import com.stalllease.manager.billing.dto.RentInvoiceResponse;
import com.stalllease.manager.billing.dto.RevenueReportResponse;
import com.stalllease.manager.contract.dto.LeaseContractCreateRequest;
import com.stalllease.manager.contract.dto.LeaseContractRenewRequest;
import com.stalllease.manager.contract.dto.LeaseContractResponse;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.lease.dto.LeaseApplicationCreateRequest;
import com.stalllease.manager.lease.dto.LeaseApplicationResponse;
import com.stalllease.manager.lease.dto.LeaseApplicationReviewRequest;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.notification.dto.NotificationResponse;
import com.stalllease.manager.notification.entity.NotificationType;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.vnpay.VnPayCreateRequest;
import com.stalllease.manager.payment.vnpay.VnPayPaymentResponse;
import com.stalllease.manager.stall.dto.StallResponse;
import com.stalllease.manager.task.dto.AdminTaskResponse;
import com.stalllease.manager.task.dto.AdminTaskType;
import com.stalllease.manager.tenant.dto.TenantDashboardSummaryResponse;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LeaseApplicationApiSmokeTests {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void tenantCanCreateApplicationPaysDepositCreatesContractAndPaysRentInvoice() {
        String baseUrl = "http://localhost:" + port;
        String tenantEmail = "lease.day7." + System.nanoTime() + "@example.com";

        ResponseEntity<EmailVerificationChallengeResponse> register = restTemplate.postForEntity(
                baseUrl + "/api/auth/register",
                new RegisterRequest("Khách thuê Day 7", tenantEmail, "0907000007", "123456"),
                EmailVerificationChallengeResponse.class
        );

        assertThat(register.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(register.getBody()).isNotNull();

        ResponseEntity<AuthResponse> verification = restTemplate.postForEntity(
                baseUrl + "/api/auth/verify-email",
                new EmailVerificationRequest(tenantEmail, register.getBody().demoOtp()),
                AuthResponse.class
        );
        assertThat(verification.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(verification.getBody()).isNotNull();

        HttpHeaders tenantHeaders = new HttpHeaders();
        tenantHeaders.setBearerAuth(verification.getBody().accessToken());

        ResponseEntity<StallResponse[]> stalls = restTemplate.getForEntity(
                baseUrl + "/api/public/stalls?search=C-06",
                StallResponse[].class
        );
        assertThat(stalls.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(stalls.getBody()).isNotNull();
        assertThat(stalls.getBody()).hasSize(1);
        assertThat(stalls.getBody()[0].status()).isEqualTo("AVAILABLE");

        Long stallId = stalls.getBody()[0].id();
        LeaseApplicationCreateRequest createRequest = new LeaseApplicationCreateRequest(
                stallId,
                LocalDate.now().plusDays(10),
                LocalDate.now().plusMonths(6),
                "Cà phê và đồ uống",
                "Cần setup quầy vào cuối tuần"
        );

        ResponseEntity<LeaseApplicationResponse> created = restTemplate.exchange(
                baseUrl + "/api/tenant/applications",
                HttpMethod.POST,
                new HttpEntity<>(createRequest, tenantHeaders),
                LeaseApplicationResponse.class
        );

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().status()).isEqualTo(LeaseApplicationStatus.PENDING);
        assertThat(created.getBody().stallCode()).isEqualTo("C-06");

        ResponseEntity<AuthResponse> staffLogin = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new LoginRequest("staff@gmail.com", "123456"),
                AuthResponse.class
        );
        assertThat(staffLogin.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(staffLogin.getBody()).isNotNull();

        HttpHeaders staffHeaders = new HttpHeaders();
        staffHeaders.setBearerAuth(staffLogin.getBody().accessToken());

        ResponseEntity<LeaseApplicationResponse[]> pendingApplications = restTemplate.exchange(
                baseUrl + "/api/admin/applications?status=PENDING",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                LeaseApplicationResponse[].class
        );

        assertThat(pendingApplications.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(pendingApplications.getBody()).isNotNull();
        assertThat(Arrays.stream(pendingApplications.getBody()).map(LeaseApplicationResponse::id))
                .contains(created.getBody().id());

        ResponseEntity<AdminTaskResponse[]> reviewTasks = restTemplate.exchange(
                baseUrl + "/api/admin/tasks",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                AdminTaskResponse[].class
        );
        assertThat(reviewTasks.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(reviewTasks.getBody()).isNotNull();
        assertThat(Arrays.stream(reviewTasks.getBody()).map(AdminTaskResponse::type))
                .contains(AdminTaskType.LEASE_APPLICATION_REVIEW);

        ResponseEntity<LeaseApplicationResponse> depositPending = restTemplate.exchange(
                baseUrl + "/api/admin/applications/" + created.getBody().id() + "/review",
                HttpMethod.PATCH,
                new HttpEntity<>(
                        new LeaseApplicationReviewRequest(LeaseApplicationStatus.APPROVED, "Hồ sơ hợp lệ, gửi yêu cầu đặt cọc"),
                        staffHeaders
                ),
                LeaseApplicationResponse.class
        );

        assertThat(depositPending.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(depositPending.getBody()).isNotNull();
        assertThat(depositPending.getBody().status()).isEqualTo(LeaseApplicationStatus.DEPOSIT_PENDING);
        assertThat(depositPending.getBody().depositPaymentStatus()).isEqualTo(PaymentStatus.UNPAID);
        assertThat(depositPending.getBody().depositDueAt()).isNotNull();
        assertThat(depositPending.getBody().reviewedByName()).isNotBlank();

        ResponseEntity<VnPayPaymentResponse> vnPayPayment = restTemplate.exchange(
                baseUrl + "/api/tenant/applications/" + created.getBody().id() + "/deposit/vnpay",
                HttpMethod.POST,
                new HttpEntity<>(new VnPayCreateRequest(null, "vn"), tenantHeaders),
                VnPayPaymentResponse.class
        );

        assertThat(vnPayPayment.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(vnPayPayment.getBody()).isNotNull();
        assertThat(vnPayPayment.getBody().paymentUrl()).startsWith("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?");
        assertThat(vnPayPayment.getBody().paymentUrl()).contains("vnp_Version=2.1.0", "vnp_SecureHash=");

        Map<String, String> callback = new TreeMap<>();
        callback.put("vnp_Amount", depositPending.getBody().depositAmount()
                .multiply(BigDecimal.valueOf(100)).setScale(0).toPlainString());
        callback.put("vnp_BankCode", "NCB");
        callback.put("vnp_PayDate", "20260715150500");
        callback.put("vnp_ResponseCode", "00");
        callback.put("vnp_TmnCode", "TESTCODE");
        callback.put("vnp_TransactionNo", "150720260001");
        callback.put("vnp_TransactionStatus", "00");
        callback.put("vnp_TxnRef", vnPayPayment.getBody().transactionReference());
        callback.put("vnp_SecureHash", signVnPay(callback));

        ResponseEntity<Map> firstIpn = restTemplate.getForEntity(
                baseUrl + "/api/payments/vnpay/ipn?" + query(callback)
                        + "&vnp_SecureHash=" + callback.get("vnp_SecureHash"),
                Map.class
        );
        assertThat(firstIpn.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(firstIpn.getBody()).containsEntry("RspCode", "00");

        ResponseEntity<Map> repeatedIpn = restTemplate.getForEntity(
                baseUrl + "/api/payments/vnpay/ipn?" + query(callback)
                        + "&vnp_SecureHash=" + callback.get("vnp_SecureHash"),
                Map.class
        );
        assertThat(repeatedIpn.getBody()).containsEntry("RspCode", "02");

        ResponseEntity<LeaseApplicationResponse[]> paidApplications = restTemplate.exchange(
                baseUrl + "/api/tenant/applications",
                HttpMethod.GET,
                new HttpEntity<>(tenantHeaders),
                LeaseApplicationResponse[].class
        );
        LeaseApplicationResponse paid = Arrays.stream(paidApplications.getBody())
                .filter(application -> application.id().equals(created.getBody().id()))
                .findFirst()
                .orElseThrow();

        assertThat(paid.status()).isEqualTo(LeaseApplicationStatus.DEPOSIT_PAID);
        assertThat(paid.depositPaymentStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(paid.depositTransactionCode()).startsWith("VNP-");
        assertThat(paid.depositPaymentMethod().name()).isEqualTo("VNPAY");
        assertThat(paid.depositPaidAt()).isNotNull();

        ResponseEntity<StallResponse> reservedStall = restTemplate.getForEntity(
                baseUrl + "/api/public/stalls/" + stallId,
                StallResponse.class
        );
        assertThat(reservedStall.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(reservedStall.getBody()).isNotNull();
        assertThat(reservedStall.getBody().status()).isEqualTo("RESERVED");

        ResponseEntity<LeaseContractResponse> contract = restTemplate.exchange(
                baseUrl + "/api/admin/contracts/from-application/" + created.getBody().id(),
                HttpMethod.POST,
                new HttpEntity<>(new LeaseContractCreateRequest("Điều khoản hợp đồng demo Day 8"), staffHeaders),
                LeaseContractResponse.class
        );

        assertThat(contract.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(contract.getBody()).isNotNull();
        assertThat(contract.getBody().status()).isEqualTo(ContractStatus.ACTIVE);
        assertThat(contract.getBody().contractNumber()).startsWith("HD-");
        assertThat(contract.getBody().leaseApplicationId()).isEqualTo(created.getBody().id());

        ResponseEntity<LeaseContractResponse[]> expiringContracts = restTemplate.exchange(
                baseUrl + "/api/admin/contracts?expiringWithinDays=365",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                LeaseContractResponse[].class
        );
        assertThat(expiringContracts.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(expiringContracts.getBody()).isNotNull();
        assertThat(Arrays.stream(expiringContracts.getBody()).map(LeaseContractResponse::id))
                .contains(contract.getBody().id());

        LocalDate renewedEndDate = contract.getBody().endDate().plusMonths(1);
        BigDecimal renewedMonthlyRent = contract.getBody().monthlyRent().add(new BigDecimal("100000.00"));
        ResponseEntity<LeaseContractResponse> renewedContract = restTemplate.exchange(
                baseUrl + "/api/admin/contracts/" + contract.getBody().id() + "/renew",
                HttpMethod.PATCH,
                new HttpEntity<>(
                        new LeaseContractRenewRequest(renewedEndDate, renewedMonthlyRent, "Gia hạn demo Day 11"),
                        staffHeaders
                ),
                LeaseContractResponse.class
        );
        assertThat(renewedContract.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(renewedContract.getBody()).isNotNull();
        assertThat(renewedContract.getBody().status()).isEqualTo(ContractStatus.ACTIVE);
        assertThat(renewedContract.getBody().endDate()).isEqualTo(renewedEndDate);
        assertThat(renewedContract.getBody().monthlyRent()).isEqualByComparingTo(renewedMonthlyRent);
        assertThat(renewedContract.getBody().terms()).contains("Gia hạn demo Day 11");
        assertThat(renewedContract.getBody().daysUntilEnd()).isGreaterThan(contract.getBody().daysUntilEnd());

        String billingPeriod = YearMonth.now().toString();
        ResponseEntity<RentInvoiceResponse> invoice = restTemplate.exchange(
                baseUrl + "/api/admin/rent-invoices/contracts/" + renewedContract.getBody().id(),
                HttpMethod.POST,
                new HttpEntity<>(
                        new RentInvoiceCreateRequest(billingPeriod, LocalDate.now().plusDays(5), "Hóa đơn tiền thuê Day 9"),
                        staffHeaders
                ),
                RentInvoiceResponse.class
        );

        assertThat(invoice.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(invoice.getBody()).isNotNull();
        assertThat(invoice.getBody().type()).isEqualTo(PaymentType.MONTHLY_RENT);
        assertThat(invoice.getBody().status()).isEqualTo(PaymentStatus.UNPAID);
        assertThat(invoice.getBody().billingPeriod()).isEqualTo(billingPeriod);
        assertThat(invoice.getBody().leaseContractId()).isEqualTo(renewedContract.getBody().id());

        ResponseEntity<AdminTaskResponse[]> rentTasks = restTemplate.exchange(
                baseUrl + "/api/admin/tasks",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                AdminTaskResponse[].class
        );
        assertThat(rentTasks.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(rentTasks.getBody()).isNotNull();
        assertThat(Arrays.stream(rentTasks.getBody()).map(AdminTaskResponse::type))
                .contains(AdminTaskType.RENT_DUE_SOON);

        ResponseEntity<AdminTaskResponse[]> filteredRentTasks = restTemplate.exchange(
                baseUrl + "/api/admin/tasks?type=RENT_DUE_SOON&priority=HIGH",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                AdminTaskResponse[].class
        );
        assertThat(filteredRentTasks.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(filteredRentTasks.getBody()).isNotNull();
        assertThat(filteredRentTasks.getBody()).isNotEmpty();
        assertThat(filteredRentTasks.getBody()).allSatisfy(task -> {
            assertThat(task.type()).isEqualTo(AdminTaskType.RENT_DUE_SOON);
            assertThat(task.priority().name()).isEqualTo("HIGH");
        });

        ResponseEntity<String> taskCsv = restTemplate.exchange(
                baseUrl + "/api/admin/tasks/export.csv?type=RENT_DUE_SOON",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                String.class
        );
        assertThat(taskCsv.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(taskCsv.getBody()).contains("Ma viec");
        assertThat(taskCsv.getBody()).contains("RENT_DUE_SOON");

        ResponseEntity<NotificationResponse[]> tenantNotifications = restTemplate.exchange(
                baseUrl + "/api/notifications",
                HttpMethod.GET,
                new HttpEntity<>(tenantHeaders),
                NotificationResponse[].class
        );
        assertThat(tenantNotifications.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(tenantNotifications.getBody()).isNotNull();
        NotificationResponse rentDueNotification = Arrays.stream(tenantNotifications.getBody())
                .filter(notification -> notification.type() == NotificationType.RENT_DUE_SOON)
                .findFirst()
                .orElseThrow();
        assertThat(rentDueNotification.unread()).isTrue();
        assertThat(rentDueNotification.actionUrl()).isEqualTo("/tenant/payments");

        ResponseEntity<TenantDashboardSummaryResponse> tenantDashboard = restTemplate.exchange(
                baseUrl + "/api/tenant/dashboard/summary",
                HttpMethod.GET,
                new HttpEntity<>(tenantHeaders),
                TenantDashboardSummaryResponse.class
        );
        assertThat(tenantDashboard.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(tenantDashboard.getBody()).isNotNull();
        assertThat(tenantDashboard.getBody().profile().email()).isEqualTo(tenantEmail);
        assertThat(tenantDashboard.getBody().activeContracts()).isGreaterThanOrEqualTo(1);
        assertThat(tenantDashboard.getBody().unpaidInvoices()).isGreaterThanOrEqualTo(1);
        assertThat(tenantDashboard.getBody().nextInvoice()).isNotNull();
        assertThat(tenantDashboard.getBody().nextInvoice().id()).isEqualTo(invoice.getBody().id());
        assertThat(tenantDashboard.getBody().actions()).anySatisfy(action -> assertThat(action.type()).isEqualTo("RENT"));

        ResponseEntity<NotificationResponse> readNotification = restTemplate.exchange(
                baseUrl + "/api/notifications/" + rentDueNotification.id() + "/read",
                HttpMethod.PATCH,
                new HttpEntity<>(tenantHeaders),
                NotificationResponse.class
        );
        assertThat(readNotification.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(readNotification.getBody()).isNotNull();
        assertThat(readNotification.getBody().unread()).isFalse();

        ResponseEntity<LeaseContractResponse[]> myContracts = restTemplate.exchange(
                baseUrl + "/api/tenant/contracts",
                HttpMethod.GET,
                new HttpEntity<>(tenantHeaders),
                LeaseContractResponse[].class
        );
        assertThat(myContracts.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(myContracts.getBody()).isNotNull();
        assertThat(Arrays.stream(myContracts.getBody()).map(LeaseContractResponse::id))
                .contains(renewedContract.getBody().id());

        ResponseEntity<byte[]> downloadedContract = restTemplate.exchange(
                baseUrl + "/api/tenant/contracts/" + renewedContract.getBody().id() + "/download",
                HttpMethod.GET,
                new HttpEntity<>(tenantHeaders),
                byte[].class
        );
        assertThat(downloadedContract.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(downloadedContract.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(downloadedContract.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION)).contains(".pdf");
        assertThat(downloadedContract.getBody()).isNotNull();
        assertThat(downloadedContract.getBody().length).isGreaterThan(1_000);
        assertThat(new String(downloadedContract.getBody(), StandardCharsets.ISO_8859_1))
                .startsWith("%PDF-1.4")
                .contains(renewedContract.getBody().contractNumber());
        writePdfPreview("sample-contract.pdf", downloadedContract.getBody());

        ResponseEntity<RentInvoiceResponse[]> myInvoices = restTemplate.exchange(
                baseUrl + "/api/tenant/rent-invoices",
                HttpMethod.GET,
                new HttpEntity<>(tenantHeaders),
                RentInvoiceResponse[].class
        );
        assertThat(myInvoices.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(myInvoices.getBody()).isNotNull();
        assertThat(Arrays.stream(myInvoices.getBody()).map(RentInvoiceResponse::id))
                .contains(invoice.getBody().id());

        ResponseEntity<RentInvoiceResponse> paidRentInvoice = restTemplate.exchange(
                baseUrl + "/api/tenant/rent-invoices/" + invoice.getBody().id() + "/mock-pay",
                HttpMethod.POST,
                new HttpEntity<>(
                        new MockRentPaymentRequest("Khách thuê Day 9", "Thanh toán tiền thuê tháng demo"),
                        tenantHeaders
                ),
                RentInvoiceResponse.class
        );
        assertThat(paidRentInvoice.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(paidRentInvoice.getBody()).isNotNull();
        assertThat(paidRentInvoice.getBody().status()).isEqualTo(PaymentStatus.PAID);
        assertThat(paidRentInvoice.getBody().transactionCode()).startsWith("RENT-");

        ResponseEntity<byte[]> downloadedInvoice = restTemplate.exchange(
                baseUrl + "/api/tenant/rent-invoices/" + invoice.getBody().id() + "/download",
                HttpMethod.GET,
                new HttpEntity<>(tenantHeaders),
                byte[].class
        );
        assertThat(downloadedInvoice.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(downloadedInvoice.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(downloadedInvoice.getBody()).isNotNull();
        assertThat(downloadedInvoice.getBody().length).isGreaterThan(1_000);
        assertThat(new String(downloadedInvoice.getBody(), StandardCharsets.ISO_8859_1))
                .startsWith("%PDF-1.4")
                .contains("RENT INVOICE");
        writePdfPreview("sample-rent-invoice.pdf", downloadedInvoice.getBody());

        ResponseEntity<RevenueReportResponse> revenueReport = restTemplate.exchange(
                baseUrl + "/api/admin/reports/revenue?from=" + billingPeriod + "&to=" + billingPeriod,
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                RevenueReportResponse.class
        );
        assertThat(revenueReport.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(revenueReport.getBody()).isNotNull();
        assertThat(revenueReport.getBody().paidInvoices()).isGreaterThanOrEqualTo(1);
        assertThat(revenueReport.getBody().paidAmount()).isGreaterThanOrEqualTo(invoice.getBody().amount());
        assertThat(revenueReport.getBody().months()).hasSize(1);

        ResponseEntity<String> invoiceCsv = restTemplate.exchange(
                baseUrl + "/api/admin/rent-invoices/export.csv?billingPeriod=" + billingPeriod,
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                String.class
        );
        assertThat(invoiceCsv.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(invoiceCsv.getBody()).contains("Ma hoa don");
        assertThat(invoiceCsv.getBody()).contains(paidRentInvoice.getBody().transactionCode());

        ResponseEntity<StallResponse> occupiedStall = restTemplate.getForEntity(
                baseUrl + "/api/public/stalls/" + stallId,
                StallResponse.class
        );
        assertThat(occupiedStall.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(occupiedStall.getBody()).isNotNull();
        assertThat(occupiedStall.getBody().status()).isEqualTo("OCCUPIED");
    }

    private String signVnPay(Map<String, String> parameters) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            hmac.init(new SecretKeySpec("test-vnpay-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] digest = hmac.doFinal(query(parameters).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                hex.append(String.format("%02x", value & 0xff));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private String query(Map<String, String> parameters) {
        return parameters.entrySet().stream()
                .filter(entry -> !"vnp_SecureHash".equals(entry.getKey()))
                .filter(entry -> entry.getValue() != null && !entry.getValue().isBlank())
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8)
                        + "=" + URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private void writePdfPreview(String fileName, byte[] content) {
        String previewDirectory = System.getProperty("pdf.preview.dir");
        if (previewDirectory == null || previewDirectory.isBlank()) {
            return;
        }
        try {
            Path directory = Path.of(previewDirectory);
            Files.createDirectories(directory);
            Files.write(directory.resolve(fileName), content);
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot write PDF preview", exception);
        }
    }
}
