package com.stalllease.manager;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CatalogApiSmokeTests {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    void publicCatalogReturnsSeedDataAndDashboardRequiresLogin() {
        String baseUrl = "http://localhost:" + port;

        ResponseEntity<String> stalls = restTemplate.getForEntity(baseUrl + "/api/public/stalls", String.class);
        ResponseEntity<String> dashboard = restTemplate.getForEntity(
                baseUrl + "/api/admin/dashboard/summary",
                String.class
        );

        assertThat(stalls.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(stalls.getBody()).contains("A-01", "B-01", "C-01");

        assertThat(dashboard.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void publicCatalogCanRecommendSuitableStalls() {
        String baseUrl = "http://localhost:" + port;

        ResponseEntity<String> recommendations = restTemplate.postForEntity(
                baseUrl + "/api/public/stalls/recommendations",
                Map.of(
                        "businessLine", "ẩm thực",
                        "maxMonthlyBudget", 22_000_000,
                        "minSizeM2", 18,
                        "preferredAreaCode", "A",
                        "highTrafficPriority", true,
                        "includeReserved", false
                ),
                String.class
        );

        assertThat(recommendations.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(recommendations.getBody())
                .contains("\"matchScore\"")
                .contains("\"fitLabel\"")
                .contains("\"reasons\"");
    }
}
