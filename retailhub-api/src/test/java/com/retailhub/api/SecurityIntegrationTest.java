package com.retailhub.api;

import com.retailhub.application.dto.authentication.AuthenticatedUser;
import com.retailhub.application.security.AccessTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Set;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private AccessTokenProvider accessTokenProvider;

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
    void shouldRejectProtectedEndpointWithInvalidJwt() {
        restTestClient.get()
                .uri("/api/v1/test-security/protected")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer invalid-token"
                )
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldAllowAccessToProtectedEndpointWithValidJwt() {
        String token = createAccessToken("STAFF");

        restTestClient.get()
                .uri("/api/v1/test-security/protected")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo("Authenticated successfully");
    }

    @Test
    void shouldRejectStaffAccessToAdminEndpoint() {
        String token = createAccessToken("STAFF");

        restTestClient.get()
                .uri("/api/v1/test-security/admin")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void shouldAllowAdminAccessToAdminEndpoint() {
        String token = createAccessToken("ADMIN");

        restTestClient.get()
                .uri("/api/v1/test-security/admin")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo("Admin access granted");
    }

    @Test
    void shouldRejectStaffAccessToManagerEndpoint() {
        String token = createAccessToken("STAFF");

        restTestClient.get()
                .uri("/api/v1/test-security/manager")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isForbidden();
    }

    private String createAccessToken(String role) {
        AuthenticatedUser user = new AuthenticatedUser(
                1L,
                "testuser",
                "testuser@retailhub.local",
                "Test User",
                Set.of(role)
        );

        return accessTokenProvider.generateToken(user);
    }
}
