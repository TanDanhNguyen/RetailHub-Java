
package com.retailhub.api.authentication;

import com.retailhub.api.dto.response.authentication.AuthenticationApiResponse;
import com.retailhub.api.dto.response.authentication.CurrentUserApiResponse;
import com.retailhub.application.port.output.repository.RoleRepository;
import com.retailhub.application.port.output.repository.UserRepository;
import com.retailhub.application.security.PasswordHasher;
import com.retailhub.domain.entity.Role;
import com.retailhub.domain.entity.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
class AuthenticationControllerIntegrationTest {

    private static final String PASSWORD = "TestPassword@123";

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordHasher passwordHasher;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private User testUser;
    private Long testUserId;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);

        testUser = new User(
                "authuser" + suffix,
                "authuser" + suffix + "@example.com",
                passwordHasher.hash(PASSWORD),
                "Authentication Test User"
        );

        Role staffRole = roleRepository.findByName("STAFF")
                .orElseThrow(() ->
                        new IllegalStateException("STAFF role not found")
                );

        testUser.assignRole(staffRole);

        testUser = userRepository.save(testUser);
        testUserId = testUser.getId();
    }

    @AfterEach
    void tearDown() {
        if (testUserId != null) {
            userRepository.deleteById(testUserId);
            testUserId = null;
        }
    }

    @Test
    void shouldLoginUsingUsername() {
        AuthenticationApiResponse response =
                login(testUser.getUsername());

        assertNotNull(response);
        assertNotNull(response.accessToken());
        assertNotNull(response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertTrue(response.expiresIn() > 0);
    }

    @Test
    void shouldLoginUsingEmail() {
        AuthenticationApiResponse response =
                login(testUser.getEmail());

        assertNotNull(response);
        assertNotNull(response.accessToken());
        assertNotNull(response.refreshToken());
    }

    @Test
    void shouldRejectLoginWithInvalidPassword() {
        restTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "usernameOrEmail": "%s",
                            "password": "WrongPassword@123"
                        }
                        """.formatted(testUser.getUsername()))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldRejectLoginForInactiveUser() {
        testUser.deactivate();
        userRepository.save(testUser);

        restTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "usernameOrEmail": "%s",
                            "password": "%s"
                        }
                        """.formatted(testUser.getUsername(), PASSWORD))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldRotateRefreshToken() {
        AuthenticationApiResponse loginResponse =
                login(testUser.getUsername());

        AuthenticationApiResponse refreshResponse =
                refresh(loginResponse.refreshToken());

        assertNotNull(refreshResponse.accessToken());
        assertNotNull(refreshResponse.refreshToken());

        assertNotEquals(
                loginResponse.refreshToken(),
                refreshResponse.refreshToken()
        );

        // The new refresh token must be valid.
        AuthenticationApiResponse nextResponse =
                refresh(refreshResponse.refreshToken());

        assertNotNull(nextResponse.accessToken());
        assertNotEquals(
                refreshResponse.refreshToken(),
                nextResponse.refreshToken()
        );
    }

    @Test
    void shouldRevokeEntireTokenFamilyWhenRefreshTokenIsReused() {
        AuthenticationApiResponse loginResponse =
                login(testUser.getUsername());

        AuthenticationApiResponse refreshResponse =
                refresh(loginResponse.refreshToken());

        // Reuse the old token.
        restTestClient.post()
                .uri("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "refreshToken": "%s"
                        }
                        """.formatted(loginResponse.refreshToken()))
                .exchange()
                .expectStatus().isUnauthorized();

        // The replacement token must also be invalid now.
        restTestClient.post()
                .uri("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "refreshToken": "%s"
                        }
                        """.formatted(refreshResponse.refreshToken()))
                .exchange()
                .expectStatus().isUnauthorized();

        Integer totalTokens = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM dbo.refresh_tokens
                WHERE user_id = ?
                """,
                Integer.class,
                testUserId
        );

        Integer revokedTokens = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM dbo.refresh_tokens
                WHERE user_id = ?
                  AND revoked_at IS NOT NULL
                """,
                Integer.class,
                testUserId
        );

        assertEquals(2, totalTokens);
        assertEquals(totalTokens, revokedTokens);
    }

    @Test
    void shouldLogoutAndRevokeRefreshToken() {
        AuthenticationApiResponse loginResponse =
                login(testUser.getUsername());

        restTestClient.post()
                .uri("/api/v1/auth/logout")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + loginResponse.accessToken()
                )
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "refreshToken": "%s"
                        }
                        """.formatted(loginResponse.refreshToken()))
                .exchange()
                .expectStatus().isNoContent();

        // Refresh token must no longer be usable.
        restTestClient.post()
                .uri("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "refreshToken": "%s"
                        }
                        """.formatted(loginResponse.refreshToken()))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldReturnCurrentUserWithValidAccessToken() {
        AuthenticationApiResponse loginResponse =
                login(testUser.getUsername());

        var result = restTestClient.get()
                .uri("/api/v1/auth/me")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + loginResponse.accessToken()
                )
                .exchange()
                .expectStatus().isOk()
                .expectBody(CurrentUserApiResponse.class)
                .returnResult();

        CurrentUserApiResponse response =
                result.getResponseBody();

        assertNotNull(response);
        assertEquals(testUserId, response.userId());
        assertEquals(testUser.getUsername(), response.username());
        assertEquals(testUser.getEmail(), response.email());
        assertEquals(
                Set.of("STAFF"),
                response.roles()
        );
    }

    @Test
    void shouldRejectCurrentUserRequestWithoutAuthentication() {
        restTestClient.get()
                .uri("/api/v1/auth/me")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldRejectLoginWhenRequiredFieldsAreMissing() {
        restTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "usernameOrEmail": "",
                            "password": ""
                        }
                        """)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void shouldRejectRefreshWhenTokenIsMissing() {
        restTestClient.post()
                .uri("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "refreshToken": ""
                        }
                        """)
                .exchange()
                .expectStatus().isBadRequest();
    }

    private AuthenticationApiResponse login(String identifier) {
        var result = restTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "usernameOrEmail": "%s",
                            "password": "%s"
                        }
                        """.formatted(identifier, PASSWORD))
                .exchange()
                .expectStatus().isOk()
                .expectBody(AuthenticationApiResponse.class)
                .returnResult();

        return result.getResponseBody();
    }

    private AuthenticationApiResponse refresh(String refreshToken) {
        var result = restTestClient.post()
                .uri("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                            "refreshToken": "%s"
                        }
                        """.formatted(refreshToken))
                .exchange()
                .expectStatus().isOk()
                .expectBody(AuthenticationApiResponse.class)
                .returnResult();

        return result.getResponseBody();
    }
}
