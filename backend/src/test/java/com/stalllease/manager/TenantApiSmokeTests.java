package com.stalllease.manager;

import static org.assertj.core.api.Assertions.assertThat;

import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.tenant.dto.AdminTenantDocumentResponse;
import com.stalllease.manager.tenant.dto.AdminTenantProfileResponse;
import com.stalllease.manager.tenant.dto.TenantDocumentResponse;
import com.stalllease.manager.tenant.dto.TenantProfileResponse;
import com.stalllease.manager.tenant.dto.TenantProfileUpdateRequest;
import com.stalllease.manager.tenant.dto.TenantVerificationUpdateRequest;
import com.stalllease.manager.tenant.entity.TenantDocumentType;
import com.stalllease.manager.tenant.entity.TenantType;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TenantApiSmokeTests {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void userCanUpdateTenantProfileAndUploadDocument() {
        String baseUrl = "http://localhost:" + port;
        ResponseEntity<AuthResponse> login = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new LoginRequest("user@gmail.com", "123456"),
                AuthResponse.class
        );

        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody()).isNotNull();

        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setBearerAuth(login.getBody().accessToken());

        ResponseEntity<TenantProfileResponse> profile = restTemplate.exchange(
                baseUrl + "/api/tenant/profile",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders),
                TenantProfileResponse.class
        );

        assertThat(profile.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(profile.getBody()).isNotNull();
        assertThat(profile.getBody().email()).isEqualTo("user@gmail.com");

        TenantProfileUpdateRequest updateRequest = new TenantProfileUpdateRequest(
                TenantType.BUSINESS,
                "Mộc Nhiên Coffee",
                "0909000009",
                "12 Nguyễn Huệ, Quận 1",
                "Mộc Nhiên Coffee",
                "0312345678",
                "Cà phê và quà lưu niệm",
                "Bổ sung hồ sơ Day 5"
        );

        ResponseEntity<TenantProfileResponse> updatedProfile = restTemplate.exchange(
                baseUrl + "/api/tenant/profile",
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest, authHeaders),
                TenantProfileResponse.class
        );

        assertThat(updatedProfile.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updatedProfile.getBody()).isNotNull();
        assertThat(updatedProfile.getBody().displayName()).isEqualTo("Mộc Nhiên Coffee");

        HttpHeaders multipartHeaders = new HttpHeaders();
        multipartHeaders.setBearerAuth(login.getBody().accessToken());
        multipartHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

        ByteArrayResource file = new ByteArrayResource("%PDF-1.4 demo document".getBytes()) {
            @Override
            public String getFilename() {
                return "cccd-demo.pdf";
            }
        };
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_PDF);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("documentType", TenantDocumentType.ID_CARD.name());
        form.add("file", new HttpEntity<>(file, fileHeaders));

        ResponseEntity<TenantDocumentResponse> uploadedDocument = restTemplate.exchange(
                baseUrl + "/api/tenant/documents",
                HttpMethod.POST,
                new HttpEntity<>(form, multipartHeaders),
                TenantDocumentResponse.class
        );

        assertThat(uploadedDocument.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(uploadedDocument.getBody()).isNotNull();
        assertThat(uploadedDocument.getBody().originalFileName()).isEqualTo("cccd-demo.pdf");

        ResponseEntity<TenantDocumentResponse[]> documents = restTemplate.exchange(
                baseUrl + "/api/tenant/documents",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders),
                TenantDocumentResponse[].class
        );

        assertThat(documents.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(documents.getBody()).isNotNull();
        assertThat(documents.getBody()).isNotEmpty();

        ResponseEntity<AuthResponse> staffLogin = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new LoginRequest("staff@gmail.com", "123456"),
                AuthResponse.class
        );
        assertThat(staffLogin.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(staffLogin.getBody()).isNotNull();

        HttpHeaders staffHeaders = new HttpHeaders();
        staffHeaders.setBearerAuth(staffLogin.getBody().accessToken());

        ResponseEntity<String> staffTenantProfile = restTemplate.exchange(
                baseUrl + "/api/tenant/profile",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                String.class
        );
        assertThat(staffTenantProfile.getStatusCode()).isIn(HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN);

        ResponseEntity<AdminTenantProfileResponse[]> adminTenants = restTemplate.exchange(
                baseUrl + "/api/admin/tenants?status=PENDING_REVIEW&search=Mộc",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                AdminTenantProfileResponse[].class
        );

        assertThat(adminTenants.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminTenants.getBody()).isNotNull();
        AdminTenantProfileResponse tenantForReview = Arrays.stream(adminTenants.getBody())
                .filter(tenant -> tenant.id().equals(updatedProfile.getBody().id()))
                .findFirst()
                .orElseThrow();
        assertThat(tenantForReview.documentCount()).isGreaterThanOrEqualTo(1);

        ResponseEntity<AdminTenantDocumentResponse[]> adminDocuments = restTemplate.exchange(
                baseUrl + "/api/admin/tenants/" + tenantForReview.id() + "/documents",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                AdminTenantDocumentResponse[].class
        );
        assertThat(adminDocuments.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminDocuments.getBody()).isNotNull();
        assertThat(adminDocuments.getBody()).isNotEmpty();

        ResponseEntity<AdminTenantProfileResponse> verifiedTenant = restTemplate.exchange(
                baseUrl + "/api/admin/tenants/" + tenantForReview.id() + "/verification",
                HttpMethod.PATCH,
                new HttpEntity<>(
                        new TenantVerificationUpdateRequest(TenantVerificationStatus.VERIFIED, "Hồ sơ hợp lệ"),
                        staffHeaders
                ),
                AdminTenantProfileResponse.class
        );

        assertThat(verifiedTenant.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(verifiedTenant.getBody()).isNotNull();
        assertThat(verifiedTenant.getBody().verificationStatus()).isEqualTo(TenantVerificationStatus.VERIFIED);
        assertThat(verifiedTenant.getBody().notes()).isEqualTo("Hồ sơ hợp lệ");
    }
}
