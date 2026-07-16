package com.stalllease.manager;

import static org.assertj.core.api.Assertions.assertThat;

import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.EmailVerificationChallengeResponse;
import com.stalllease.manager.auth.dto.EmailVerificationRequest;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.auth.dto.RegisterRequest;
import com.stalllease.manager.tenant.dto.TenantDocumentResponse;
import com.stalllease.manager.tenant.entity.TenantDocumentType;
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
class SecurityRoleApiTests {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void protectedEndpointsReturn401ForAnonymousAnd403ForWrongRole() {
        String baseUrl = baseUrl();

        ResponseEntity<String> anonymousAdmin = restTemplate.getForEntity(
                baseUrl + "/api/admin/dashboard/summary",
                String.class
        );
        assertSecurityError(anonymousAdmin, HttpStatus.UNAUTHORIZED);

        AuthResponse tenantRegistration = registerTenant("role-boundary");

        ResponseEntity<String> tenantAdmin = restTemplate.exchange(
                baseUrl + "/api/admin/dashboard/summary",
                HttpMethod.GET,
                new HttpEntity<>(bearer(tenantRegistration)),
                String.class
        );
        assertSecurityError(tenantAdmin, HttpStatus.FORBIDDEN);

        AuthResponse staff = login("staff@gmail.com", "123456");
        ResponseEntity<String> staffTenant = restTemplate.exchange(
                baseUrl + "/api/tenant/dashboard/summary",
                HttpMethod.GET,
                new HttpEntity<>(bearer(staff)),
                String.class
        );
        assertSecurityError(staffTenant, HttpStatus.FORBIDDEN);

        ResponseEntity<String> disabledH2Console = restTemplate.getForEntity(
                baseUrl + "/h2-console/",
                String.class
        );
        assertSecurityError(disabledH2Console, HttpStatus.UNAUTHORIZED);
    }

    @Test
    void staffCanOperateSharedAdminApisButCannotEnterAdminOnlyNamespaces() {
        String baseUrl = baseUrl();
        AuthResponse staff = login("staff@gmail.com", "123456");
        HttpHeaders staffHeaders = bearer(staff);

        ResponseEntity<String> sharedDashboard = restTemplate.exchange(
                baseUrl + "/api/admin/dashboard/summary",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                String.class
        );
        assertThat(sharedDashboard.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> users = restTemplate.exchange(
                baseUrl + "/api/admin/users",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                String.class
        );
        assertSecurityError(users, HttpStatus.FORBIDDEN);

        ResponseEntity<String> settings = restTemplate.exchange(
                baseUrl + "/api/admin/settings",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                String.class
        );
        assertSecurityError(settings, HttpStatus.FORBIDDEN);
    }

    @Test
    void adminCanAccessAdminOnlyUserAndSettingsModules() {
        String baseUrl = baseUrl();
        AuthResponse admin = login("admin@gmail.com", "123456");
        HttpHeaders adminHeaders = bearer(admin);

        ResponseEntity<String> users = restTemplate.exchange(
                baseUrl + "/api/admin/users",
                HttpMethod.GET,
                new HttpEntity<>(adminHeaders),
                String.class
        );
        assertThat(users.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> settings = restTemplate.exchange(
                baseUrl + "/api/admin/settings",
                HttpMethod.GET,
                new HttpEntity<>(adminHeaders),
                String.class
        );
        assertThat(settings.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void tenantCannotDownloadAnotherTenantsDocument() {
        String baseUrl = baseUrl();
        AuthResponse owner = registerTenant("document-owner");
        AuthResponse otherTenant = registerTenant("document-other");

        HttpHeaders multipartHeaders = bearer(owner);
        multipartHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

        ByteArrayResource file = new ByteArrayResource("%PDF-1.4 security ownership test".getBytes()) {
            @Override
            public String getFilename() {
                return "ownership-test.pdf";
            }
        };
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_PDF);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("documentType", TenantDocumentType.ID_CARD.name());
        form.add("file", new HttpEntity<>(file, fileHeaders));

        ResponseEntity<TenantDocumentResponse> uploaded = restTemplate.exchange(
                baseUrl + "/api/tenant/documents",
                HttpMethod.POST,
                new HttpEntity<>(form, multipartHeaders),
                TenantDocumentResponse.class
        );
        assertThat(uploaded.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(uploaded.getBody()).isNotNull();

        ResponseEntity<String> crossTenantDownload = restTemplate.exchange(
                baseUrl + "/api/tenant/documents/" + uploaded.getBody().id() + "/download",
                HttpMethod.GET,
                new HttpEntity<>(bearer(otherTenant)),
                String.class
        );
        assertThat(crossTenantDownload.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private AuthResponse login(String email, String password) {
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                baseUrl() + "/api/auth/login",
                new LoginRequest(email, password),
                AuthResponse.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        return response.getBody();
    }

    private AuthResponse registerTenant(String prefix) {
        String email = prefix + "." + System.nanoTime() + "@example.com";
        ResponseEntity<EmailVerificationChallengeResponse> response = restTemplate.postForEntity(
                baseUrl() + "/api/auth/register",
                new RegisterRequest(
                        "Tenant security test",
                        email,
                        "0909000002",
                        "123456"
                ),
                EmailVerificationChallengeResponse.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();

        ResponseEntity<AuthResponse> verification = restTemplate.postForEntity(
                baseUrl() + "/api/auth/verify-email",
                new EmailVerificationRequest(email, response.getBody().demoOtp()),
                AuthResponse.class
        );
        assertThat(verification.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(verification.getBody()).isNotNull();
        return verification.getBody();
    }

    private HttpHeaders bearer(AuthResponse response) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(response.accessToken());
        return headers;
    }

    private void assertSecurityError(ResponseEntity<String> response, HttpStatus expectedStatus) {
        assertThat(response.getStatusCode()).isEqualTo(expectedStatus);
        assertThat(response.getHeaders().getContentType()).isNotNull();
        assertThat(response.getHeaders().getContentType().toString()).startsWith("application/json");
        assertThat(response.getBody()).contains("\"status\":" + expectedStatus.value());
        assertThat(response.getBody()).contains("\"error\":\"" + expectedStatus.getReasonPhrase() + "\"");
    }

    private String baseUrl() {
        return "http://localhost:" + port;
    }
}
