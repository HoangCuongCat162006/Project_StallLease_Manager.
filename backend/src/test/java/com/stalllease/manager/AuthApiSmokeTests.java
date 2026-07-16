package com.stalllease.manager;

import static org.assertj.core.api.Assertions.assertThat;

import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.EmailVerificationChallengeResponse;
import com.stalllease.manager.auth.dto.EmailVerificationRequest;
import com.stalllease.manager.auth.dto.ForgotPasswordRequest;
import com.stalllease.manager.auth.dto.ForgotPasswordResponse;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.auth.dto.RegisterRequest;
import com.stalllease.manager.auth.dto.ResendEmailVerificationRequest;
import com.stalllease.manager.auth.dto.ResetPasswordRequest;
import com.stalllease.manager.auth.entity.UserRole;
import com.stalllease.manager.stall.dto.StallResponse;
import com.stalllease.manager.stall.dto.StallStatusUpdateRequest;
import com.stalllease.manager.stall.entity.StallStatus;
import org.junit.jupiter.api.Test;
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
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthApiSmokeTests {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void registrationRequiresEmailVerificationBeforeLogin() {
        String baseUrl = "http://localhost:" + port;
        String email = "verification." + System.nanoTime() + "@example.com";

        ResponseEntity<EmailVerificationChallengeResponse> registration = restTemplate.postForEntity(
                baseUrl + "/api/auth/register",
                new RegisterRequest("Email verification test", email, "0904000001", "123456"),
                EmailVerificationChallengeResponse.class
        );

        assertThat(registration.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(registration.getBody()).isNotNull();
        assertThat(registration.getBody().email()).isEqualTo(email);
        assertThat(registration.getBody().demoOtp()).hasSize(6);
        assertThat(registration.getBody().resendsRemaining()).isEqualTo(2);

        ResponseEntity<String> blockedLogin = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new LoginRequest(email, "123456"),
                String.class
        );
        assertThat(blockedLogin.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        String wrongOtpValue = registration.getBody().demoOtp().equals("000000") ? "111111" : "000000";
        ResponseEntity<String> wrongOtp = restTemplate.postForEntity(
                baseUrl + "/api/auth/verify-email",
                new EmailVerificationRequest(email, wrongOtpValue),
                String.class
        );
        assertThat(wrongOtp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<AuthResponse> verified = restTemplate.postForEntity(
                baseUrl + "/api/auth/verify-email",
                new EmailVerificationRequest(email, registration.getBody().demoOtp()),
                AuthResponse.class
        );
        assertThat(verified.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(verified.getBody()).isNotNull();
        assertThat(verified.getBody().user().emailVerified()).isTrue();
        assertThat(verified.getBody().accessToken()).isNotBlank();

        ResponseEntity<AuthResponse> login = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new LoginRequest(email, "123456"),
                AuthResponse.class
        );
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void resendVerificationOtpIsRateLimitedByConfiguredMaximum() {
        String baseUrl = "http://localhost:" + port;
        String email = "resend." + System.nanoTime() + "@example.com";

        ResponseEntity<EmailVerificationChallengeResponse> registration = restTemplate.postForEntity(
                baseUrl + "/api/auth/register",
                new RegisterRequest("OTP resend test", email, "0904000002", "123456"),
                EmailVerificationChallengeResponse.class
        );
        assertThat(registration.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        for (int expectedRemaining = 1; expectedRemaining >= 0; expectedRemaining--) {
            ResponseEntity<EmailVerificationChallengeResponse> resend = restTemplate.postForEntity(
                    baseUrl + "/api/auth/resend-verification",
                    new ResendEmailVerificationRequest(email),
                    EmailVerificationChallengeResponse.class
            );
            assertThat(resend.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(resend.getBody()).isNotNull();
            assertThat(resend.getBody().resendsRemaining()).isEqualTo(expectedRemaining);
        }

        ResponseEntity<String> limited = restTemplate.postForEntity(
                baseUrl + "/api/auth/resend-verification",
                new ResendEmailVerificationRequest(email),
                String.class
        );
        assertThat(limited.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void adminLoginCanReadProtectedDashboard() {
        String baseUrl = "http://localhost:" + port;

        ResponseEntity<AuthResponse> login = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new LoginRequest("admin@gmail.com", "123456"),
                AuthResponse.class
        );

        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody()).isNotNull();
        assertThat(login.getBody().accessToken()).isNotBlank();
        assertThat(login.getBody().user().role()).isEqualTo(UserRole.ADMIN);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(login.getBody().accessToken());

        ResponseEntity<String> dashboard = restTemplate.exchange(
                baseUrl + "/api/admin/dashboard/summary",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertThat(dashboard.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(dashboard.getBody()).contains("\"totalStalls\":30");
    }

    @Test
    void forgotPasswordOtpCanResetDemoUserPassword() {
        String baseUrl = "http://localhost:" + port;

        ResponseEntity<ForgotPasswordResponse> forgotPassword = restTemplate.postForEntity(
                baseUrl + "/api/auth/forgot-password",
                new ForgotPasswordRequest("user@gmail.com"),
                ForgotPasswordResponse.class
        );

        assertThat(forgotPassword.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(forgotPassword.getBody()).isNotNull();
        assertThat(forgotPassword.getBody().demoOtp()).hasSize(6);

        ResponseEntity<String> resetPassword = restTemplate.postForEntity(
                baseUrl + "/api/auth/reset-password",
                new ResetPasswordRequest("user@gmail.com", forgotPassword.getBody().demoOtp(), "654321"),
                String.class
        );

        assertThat(resetPassword.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<AuthResponse> loginWithNewPassword = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new LoginRequest("user@gmail.com", "654321"),
                AuthResponse.class
        );

        assertThat(loginWithNewPassword.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginWithNewPassword.getBody()).isNotNull();
        assertThat(loginWithNewPassword.getBody().user().role()).isEqualTo(UserRole.USER);
    }

    @Test
    void adminCanListAndUpdateStallStatus() {
        String baseUrl = "http://localhost:" + port;
        ResponseEntity<AuthResponse> login = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new LoginRequest("admin@gmail.com", "123456"),
                AuthResponse.class
        );

        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody()).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(login.getBody().accessToken());

        ResponseEntity<StallResponse[]> stalls = restTemplate.exchange(
                baseUrl + "/api/admin/stalls?search=A-01",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                StallResponse[].class
        );

        assertThat(stalls.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(stalls.getBody()).isNotNull();
        assertThat(stalls.getBody()).hasSize(1);

        Long stallId = stalls.getBody()[0].id();
        ResponseEntity<StallResponse> updated = restTemplate.exchange(
                baseUrl + "/api/admin/stalls/" + stallId + "/status",
                HttpMethod.PATCH,
                new HttpEntity<>(new StallStatusUpdateRequest(StallStatus.MAINTENANCE), headers),
                StallResponse.class
        );

        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody()).isNotNull();
        assertThat(updated.getBody().code()).isEqualTo("A-01");
        assertThat(updated.getBody().status()).isEqualTo("MAINTENANCE");
    }
}
