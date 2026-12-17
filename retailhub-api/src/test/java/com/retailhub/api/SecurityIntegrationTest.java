
package com.retailhub.api;

import com.retailhub.api.config.SecurityTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
@Import(SecurityTestConfig.class)
class SecurityIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    @Test
    void shouldAllowAccessToPublicEndpointWithoutAuthentication() {
        restTestClient.get()
                .uri("/api/v1/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void shouldRejectProtectedEndpointWithoutAuthentication() {
        restTestClient.get()
                .uri("/api/v1/test-security/protected")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldAllowAccessToProtectedEndpointWithValidCredentials() {
        String credentials = Base64.getEncoder()
                .encodeToString(
                        "testuser:testpassword"
                                .getBytes(StandardCharsets.UTF_8)
                );

        restTestClient.get()
                .uri("/api/v1/test-security/protected")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Basic " + credentials
                )
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo("Authenticated successfully");
    }

    @Test
    void shouldRejectProtectedEndpointWithInvalidCredentials() {
        String credentials = Base64.getEncoder()
                .encodeToString(
                        "testuser:wrongpassword"
                                .getBytes(StandardCharsets.UTF_8)
                );

        restTestClient.get()
                .uri("/api/v1/test-security/protected")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Basic " + credentials
                )
                .exchange()
                .expectStatus().isUnauthorized();
    }
}
