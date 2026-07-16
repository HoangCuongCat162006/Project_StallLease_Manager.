package com.stalllease.manager;

import static org.assertj.core.api.Assertions.assertThat;

import com.stalllease.manager.area.dto.AreaResponse;
import com.stalllease.manager.area.dto.AreaUpsertRequest;
import com.stalllease.manager.auth.dto.AdminUserCreateRequest;
import com.stalllease.manager.auth.dto.AdminUserResponse;
import com.stalllease.manager.auth.dto.AdminUserUpdateRequest;
import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.auth.entity.UserRole;
import com.stalllease.manager.publicsite.dto.ChatbotMessageRequest;
import com.stalllease.manager.publicsite.dto.ChatbotMessageResponse;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryRequest;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryResponse;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryStatusRequest;
import com.stalllease.manager.publicsite.entity.PublicInquiryStatus;
import com.stalllease.manager.settings.dto.SystemSettingResponse;
import com.stalllease.manager.settings.dto.SystemSettingUpdateRequest;
import com.stalllease.manager.stall.dto.StallResponse;
import com.stalllease.manager.stall.dto.StallUpsertRequest;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.entity.StallType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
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
class ManagementApiSmokeTests {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void visitorCanAskChatbotAndSubmitLeaseInquiryForStaff() {
        ResponseEntity<ChatbotMessageResponse> chatbot = restTemplate.postForEntity(
                baseUrl() + "/api/public/chatbot/messages",
                new ChatbotMessageRequest("Tôi cần chuẩn bị giấy tờ gì để thuê gian?"),
                ChatbotMessageResponse.class
        );
        assertThat(chatbot.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(chatbot.getBody()).isNotNull();
        assertThat(chatbot.getBody().answer()).contains("CCCD");
        assertThat(chatbot.getBody().suggestions()).isNotEmpty();

        ResponseEntity<StallResponse[]> stalls = restTemplate.getForEntity(
                baseUrl() + "/api/public/stalls?search=A-01",
                StallResponse[].class
        );
        assertThat(stalls.getBody()).isNotNull();
        Long stallId = stalls.getBody()[0].id();

        ResponseEntity<PublicLeaseInquiryResponse> created = restTemplate.postForEntity(
                baseUrl() + "/api/public/lease-inquiries",
                new PublicLeaseInquiryRequest(
                        stallId,
                        "Khách quan tâm",
                        "visitor." + System.nanoTime() + "@example.com",
                        "0905000001",
                        "Ẩm thực",
                        LocalDate.now().plusDays(20),
                        "Cần tư vấn thêm về điện nước"
                ),
                PublicLeaseInquiryResponse.class
        );
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().status()).isEqualTo(PublicInquiryStatus.NEW);
        assertThat(created.getBody().stallCode()).isEqualTo("A-01");

        HttpHeaders staffHeaders = bearer(login("staff@gmail.com", "123456"));
        ResponseEntity<PublicLeaseInquiryResponse[]> inquiries = restTemplate.exchange(
                baseUrl() + "/api/admin/public-inquiries?status=NEW",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                PublicLeaseInquiryResponse[].class
        );
        assertThat(inquiries.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(inquiries.getBody()).isNotNull();
        assertThat(Arrays.stream(inquiries.getBody()).map(PublicLeaseInquiryResponse::id))
                .contains(created.getBody().id());

        ResponseEntity<PublicLeaseInquiryResponse> contacted = restTemplate.exchange(
                baseUrl() + "/api/admin/public-inquiries/" + created.getBody().id(),
                HttpMethod.PATCH,
                new HttpEntity<>(
                        new PublicLeaseInquiryStatusRequest(PublicInquiryStatus.CONTACTED, "Đã gọi tư vấn"),
                        staffHeaders
                ),
                PublicLeaseInquiryResponse.class
        );
        assertThat(contacted.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(contacted.getBody()).isNotNull();
        assertThat(contacted.getBody().status()).isEqualTo(PublicInquiryStatus.CONTACTED);
    }

    @Test
    void staffCanCreateUpdateAndDeleteEmptyAreaAndStall() {
        HttpHeaders headers = bearer(login("staff@gmail.com", "123456"));
        String suffix = String.valueOf(System.nanoTime());
        String areaCode = "T" + suffix.substring(Math.max(0, suffix.length() - 6));

        ResponseEntity<AreaResponse> area = restTemplate.exchange(
                baseUrl() + "/api/admin/areas",
                HttpMethod.POST,
                new HttpEntity<>(new AreaUpsertRequest(areaCode, "Khu test CRUD", "Khu tạm", "Tầng test", 99), headers),
                AreaResponse.class
        );
        assertThat(area.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(area.getBody()).isNotNull();

        StallUpsertRequest createRequest = new StallUpsertRequest(
                area.getBody().id(),
                areaCode + "-01",
                "Gian CRUD",
                StallType.RETAIL,
                new BigDecimal("15.50"),
                new BigDecimal("12000000"),
                new BigDecimal("24000000"),
                StallStatus.AVAILABLE,
                "Gian tạo bởi smoke test",
                null,
                1,
                1
        );
        ResponseEntity<StallResponse> stall = restTemplate.exchange(
                baseUrl() + "/api/admin/stalls",
                HttpMethod.POST,
                new HttpEntity<>(createRequest, headers),
                StallResponse.class
        );
        assertThat(stall.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(stall.getBody()).isNotNull();

        StallUpsertRequest updateRequest = new StallUpsertRequest(
                area.getBody().id(),
                createRequest.code(),
                "Gian CRUD đã cập nhật",
                StallType.KIOSK,
                new BigDecimal("16.00"),
                new BigDecimal("13000000"),
                new BigDecimal("26000000"),
                StallStatus.MAINTENANCE,
                "Đã cập nhật",
                null,
                2,
                2
        );
        ResponseEntity<StallResponse> updated = restTemplate.exchange(
                baseUrl() + "/api/admin/stalls/" + stall.getBody().id(),
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest, headers),
                StallResponse.class
        );
        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody()).isNotNull();
        assertThat(updated.getBody().name()).isEqualTo("Gian CRUD đã cập nhật");
        assertThat(updated.getBody().status()).isEqualTo("MAINTENANCE");

        ResponseEntity<Void> deleteStall = restTemplate.exchange(
                baseUrl() + "/api/admin/stalls/" + stall.getBody().id(),
                HttpMethod.DELETE,
                new HttpEntity<>(headers),
                Void.class
        );
        assertThat(deleteStall.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Void> deleteArea = restTemplate.exchange(
                baseUrl() + "/api/admin/areas/" + area.getBody().id(),
                HttpMethod.DELETE,
                new HttpEntity<>(headers),
                Void.class
        );
        assertThat(deleteArea.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void adminCanManageUsersAndSettings() {
        HttpHeaders headers = bearer(login("admin@gmail.com", "123456"));
        String email = "managed." + System.nanoTime() + "@example.com";

        ResponseEntity<AdminUserResponse> created = restTemplate.exchange(
                baseUrl() + "/api/admin/users",
                HttpMethod.POST,
                new HttpEntity<>(
                        new AdminUserCreateRequest(
                                "Nhân viên mới",
                                email,
                                "0905000002",
                                "123456",
                                UserRole.STAFF,
                                true,
                                true
                        ),
                        headers
                ),
                AdminUserResponse.class
        );
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).isNotNull();

        ResponseEntity<AdminUserResponse> updated = restTemplate.exchange(
                baseUrl() + "/api/admin/users/" + created.getBody().id(),
                HttpMethod.PUT,
                new HttpEntity<>(
                        new AdminUserUpdateRequest("Nhân viên đã cập nhật", "0905000003", UserRole.USER, false, true),
                        headers
                ),
                AdminUserResponse.class
        );
        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody()).isNotNull();
        assertThat(updated.getBody().role()).isEqualTo(UserRole.USER);
        assertThat(updated.getBody().enabled()).isFalse();

        ResponseEntity<SystemSettingResponse[]> settings = restTemplate.exchange(
                baseUrl() + "/api/admin/settings",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                SystemSettingResponse[].class
        );
        assertThat(settings.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(settings.getBody()).isNotNull();
        assertThat(Arrays.stream(settings.getBody()).map(SystemSettingResponse::key))
                .contains("deposit_hold_days", "support_email");

        ResponseEntity<SystemSettingResponse> setting = restTemplate.exchange(
                baseUrl() + "/api/admin/settings/deposit_hold_days",
                HttpMethod.PUT,
                new HttpEntity<>(new SystemSettingUpdateRequest("5"), headers),
                SystemSettingResponse.class
        );
        assertThat(setting.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(setting.getBody()).isNotNull();
        assertThat(setting.getBody().value()).isEqualTo("5");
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

    private HttpHeaders bearer(AuthResponse response) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(response.accessToken());
        return headers;
    }

    private String baseUrl() {
        return "http://localhost:" + port;
    }
}
