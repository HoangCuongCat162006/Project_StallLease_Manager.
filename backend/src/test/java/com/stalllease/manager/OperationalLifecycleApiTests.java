package com.stalllease.manager;

import static org.assertj.core.api.Assertions.assertThat;

import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.billing.dto.RentInvoiceCancelRequest;
import com.stalllease.manager.billing.dto.RentInvoiceCreateRequest;
import com.stalllease.manager.billing.dto.RentInvoiceResponse;
import com.stalllease.manager.contract.dto.LeaseContractCreateRequest;
import com.stalllease.manager.contract.dto.LeaseContractResponse;
import com.stalllease.manager.contract.dto.LeaseContractTerminateRequest;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.repository.StallRepository;
import com.stalllease.manager.support.dto.SupportRequestCreateRequest;
import com.stalllease.manager.support.dto.SupportRequestResponse;
import com.stalllease.manager.support.dto.SupportRequestUpdateRequest;
import com.stalllease.manager.support.entity.SupportCategory;
import com.stalllease.manager.support.entity.SupportPriority;
import com.stalllease.manager.support.entity.SupportStatus;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:stalllease_operations_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
)
class OperationalLifecycleApiTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TenantProfileRepository tenantProfileRepository;

    @Autowired
    private StallRepository stallRepository;

    @Autowired
    private LeaseApplicationRepository leaseApplicationRepository;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void staffCanCancelInvoiceAndTerminateContractWithOutstandingDebtCleanup() {
        var tenant = tenantProfileRepository.findByUserEmailIgnoreCase("user@gmail.com").orElseThrow();
        var stall = stallRepository.findByCodeIgnoreCase("A-01").orElseThrow();
        var application = new LeaseApplication(
                tenant,
                stall,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusMonths(8),
                "Cà phê",
                "Hồ sơ kiểm thử vòng đời vận hành"
        );
        application.setStatus(LeaseApplicationStatus.DEPOSIT_PAID);
        leaseApplicationRepository.save(application);

        HttpHeaders staffHeaders = bearer(login("staff@gmail.com", "123456"));
        ResponseEntity<LeaseContractResponse> createdContract = restTemplate.exchange(
                baseUrl() + "/api/admin/contracts/from-application/" + application.getId(),
                HttpMethod.POST,
                new HttpEntity<>(new LeaseContractCreateRequest("Điều khoản kiểm thử"), staffHeaders),
                LeaseContractResponse.class
        );
        assertThat(createdContract.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(createdContract.getBody()).isNotNull();
        Long contractId = createdContract.getBody().id();

        ResponseEntity<RentInvoiceResponse> firstInvoice = createInvoice(
                contractId,
                YearMonth.now().plusMonths(1),
                staffHeaders
        );
        ResponseEntity<RentInvoiceResponse> cancelledInvoice = restTemplate.exchange(
                baseUrl() + "/api/admin/rent-invoices/" + firstInvoice.getBody().id() + "/cancel",
                HttpMethod.PATCH,
                new HttpEntity<>(new RentInvoiceCancelRequest("Lập sai kỳ hóa đơn"), staffHeaders),
                RentInvoiceResponse.class
        );
        assertThat(cancelledInvoice.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cancelledInvoice.getBody()).isNotNull();
        assertThat(cancelledInvoice.getBody().status()).isEqualTo(PaymentStatus.CANCELLED);
        assertThat(cancelledInvoice.getBody().cancellationReason()).isEqualTo("Lập sai kỳ hóa đơn");
        assertThat(cancelledInvoice.getBody().cancelledAt()).isNotNull();

        ResponseEntity<RentInvoiceResponse> outstandingInvoice = createInvoice(
                contractId,
                YearMonth.now().plusMonths(2),
                staffHeaders
        );
        ResponseEntity<LeaseContractResponse> terminated = restTemplate.exchange(
                baseUrl() + "/api/admin/contracts/" + contractId + "/terminate",
                HttpMethod.PATCH,
                new HttpEntity<>(new LeaseContractTerminateRequest("Hai bên thống nhất thanh lý sớm"), staffHeaders),
                LeaseContractResponse.class
        );
        assertThat(terminated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(terminated.getBody()).isNotNull();
        assertThat(terminated.getBody().status()).isEqualTo(ContractStatus.TERMINATED);
        assertThat(terminated.getBody().terminationReason()).isEqualTo("Hai bên thống nhất thanh lý sớm");
        assertThat(terminated.getBody().terminatedAt()).isNotNull();
        assertThat(terminated.getBody().terminatedByName()).isNotBlank();

        var cancelledOutstanding = paymentTransactionRepository.findById(outstandingInvoice.getBody().id()).orElseThrow();
        assertThat(cancelledOutstanding.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
        assertThat(cancelledOutstanding.getCancellationReason()).contains("đã chấm dứt");
        assertThat(stallRepository.findById(stall.getId()).orElseThrow().getStatus()).isEqualTo(StallStatus.AVAILABLE);
    }

    @Test
    void tenantCanCreateSupportRequestAndStaffCanResolveIt() {
        HttpHeaders tenantHeaders = bearer(login("user@gmail.com", "123456"));
        HttpHeaders staffHeaders = bearer(login("staff@gmail.com", "123456"));

        ResponseEntity<SupportRequestResponse> created = restTemplate.exchange(
                baseUrl() + "/api/tenant/support-requests",
                HttpMethod.POST,
                new HttpEntity<>(new SupportRequestCreateRequest(
                        SupportCategory.BILLING,
                        SupportPriority.HIGH,
                        "Cần kiểm tra hóa đơn tháng này",
                        "Số tiền trên hóa đơn chưa khớp với hợp đồng."
                ), tenantHeaders),
                SupportRequestResponse.class
        );
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().status()).isEqualTo(SupportStatus.OPEN);

        ResponseEntity<SupportRequestResponse[]> adminList = restTemplate.exchange(
                baseUrl() + "/api/admin/support-requests?status=OPEN&priority=HIGH",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                SupportRequestResponse[].class
        );
        assertThat(adminList.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminList.getBody()).isNotNull();
        assertThat(Arrays.stream(adminList.getBody()).map(SupportRequestResponse::id))
                .contains(created.getBody().id());

        ResponseEntity<SupportRequestResponse> resolved = restTemplate.exchange(
                baseUrl() + "/api/admin/support-requests/" + created.getBody().id(),
                HttpMethod.PATCH,
                new HttpEntity<>(new SupportRequestUpdateRequest(
                        SupportStatus.RESOLVED,
                        SupportPriority.MEDIUM,
                        "Đã đối chiếu hợp đồng và điều chỉnh lại hóa đơn."
                ), staffHeaders),
                SupportRequestResponse.class
        );
        assertThat(resolved.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resolved.getBody()).isNotNull();
        assertThat(resolved.getBody().status()).isEqualTo(SupportStatus.RESOLVED);
        assertThat(resolved.getBody().resolvedAt()).isNotNull();
        assertThat(resolved.getBody().assignedToName()).isNotBlank();

        ResponseEntity<SupportRequestResponse[]> tenantList = restTemplate.exchange(
                baseUrl() + "/api/tenant/support-requests",
                HttpMethod.GET,
                new HttpEntity<>(tenantHeaders),
                SupportRequestResponse[].class
        );
        assertThat(tenantList.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(tenantList.getBody()).isNotNull();
        assertThat(Arrays.stream(tenantList.getBody())
                .filter(item -> item.id().equals(created.getBody().id()))
                .findFirst()
                .orElseThrow()
                .staffNote()).contains("điều chỉnh");
    }

    private ResponseEntity<RentInvoiceResponse> createInvoice(
            Long contractId,
            YearMonth period,
            HttpHeaders headers
    ) {
        ResponseEntity<RentInvoiceResponse> response = restTemplate.exchange(
                baseUrl() + "/api/admin/rent-invoices/contracts/" + contractId,
                HttpMethod.POST,
                new HttpEntity<>(new RentInvoiceCreateRequest(period.toString(), null, "Hóa đơn kiểm thử"), headers),
                RentInvoiceResponse.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        return response;
    }

    private String login(String email, String password) {
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                baseUrl() + "/api/auth/login",
                new LoginRequest(email, password),
                AuthResponse.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        return response.getBody().accessToken();
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    private String baseUrl() {
        return "http://localhost:" + port;
    }
}
