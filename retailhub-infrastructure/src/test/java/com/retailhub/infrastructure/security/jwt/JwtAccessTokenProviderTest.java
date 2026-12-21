package com.retailhub.infrastructure.security.jwt;

import com.retailhub.application.dto.authentication.AuthenticatedUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtAccessTokenProviderTest {

    private static final String SECRET =
            Encoders.BASE64.encode(new byte[32]);

    private static final long EXPIRATION = 900_000L;

    private JwtAccessTokenProvider provider;

    private AuthenticatedUser user;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties(
                SECRET,
                EXPIRATION,
                604_800_000L
        );

        provider = new JwtAccessTokenProvider(properties);

        user = new AuthenticatedUser(
                1L,
                "testuser",
                "test@example.com",
                "Test User",
                Set.of("STAFF", "MANAGER")
        );
    }

    @Test
    void shouldGenerateValidAccessToken() {
        String token = provider.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(provider.validateToken(token)).isTrue();
    }

    @Test
    void shouldContainExpectedClaims() {
        String token = provider.generateToken(user);

        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getSubject()).isEqualTo("testuser");
        assertThat(claims.get("userId", Integer.class)).isEqualTo(1);
        assertThat(claims.get("username", String.class))
                .isEqualTo("testuser");
        assertThat(claims.get("email", String.class))
                .isEqualTo("test@example.com");
        assertThat(claims.get("fullName", String.class))
                .isEqualTo("Test User");
        assertThat(claims.get("roles", java.util.List.class))
                .containsExactlyInAnyOrder("STAFF", "MANAGER");
    }

    @Test
    void shouldReturnExpirationFromToken() {
        String token = provider.generateToken(user);

        Instant expiration = provider.getExpiration(token);

        assertThat(expiration).isAfter(Instant.now());
        assertThat(expiration).isBefore(
                Instant.now().plusMillis(EXPIRATION + 1_000)
        );
    }

    @Test
    void shouldRejectExpiredToken() {
        Instant now = Instant.now();

        String expiredToken = Jwts.builder()
                .subject("testuser")
                .issuedAt(Date.from(now.minusSeconds(120)))
                .expiration(Date.from(now.minusSeconds(60)))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();

        assertThat(provider.validateToken(expiredToken)).isFalse();
    }

    @Test
    void shouldRejectTokenSignedWithDifferentSecret() {
        SecretKey differentKey = Keys.hmacShaKeyFor(
                new byte[32].length == 0
                        ? new byte[32]
                        : "another-secret-key-with-at-least-32-bytes".getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                )
        );

        String token = Jwts.builder()
                .subject("testuser")
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(900)))
                .signWith(differentKey, Jwts.SIG.HS256)
                .compact();

        assertThat(provider.validateToken(token)).isFalse();
    }

    @Test
    void shouldRejectMalformedToken() {
        assertThat(provider.validateToken("invalid.jwt.token")).isFalse();
    }

    @Test
    void shouldRejectNullOrBlankToken() {
        assertThat(provider.validateToken(null)).isFalse();
        assertThat(provider.validateToken(" ")).isFalse();
    }

    @Test
    void shouldRejectInvalidSecret() {
        assertThatThrownBy(() ->
                new JwtAccessTokenProvider(
                        new JwtProperties(
                                "invalid-secret",
                                EXPIRATION,
                                604_800_000L
                        )
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JWT secret must be valid Base64");
    }

    @Test
    void shouldExtractAuthenticatedUserFromToken() {
        String token = provider.generateToken(user);

        AuthenticatedUser result = provider.getAuthenticatedUser(token);

        assertThat(result.userId()).isEqualTo(user.userId());
        assertThat(result.username()).isEqualTo(user.username());
        assertThat(result.email()).isEqualTo(user.email());
        assertThat(result.fullName()).isEqualTo(user.fullName());
        assertThat(result.roles())
                .containsExactlyInAnyOrderElementsOf(user.roles());
    }

    @Test
    void shouldRejectExpiredTokenWhenExtractingAuthenticatedUser() {
        Instant now = Instant.now();

        String expiredToken = Jwts.builder()
                .subject("testuser")
                .claim("userId", 1L)
                .claim("username", "testuser")
                .claim("email", "test@example.com")
                .claim("fullName", "Test User")
                .claim("roles", Set.of("STAFF"))
                .issuedAt(Date.from(now.minusSeconds(120)))
                .expiration(Date.from(now.minusSeconds(60)))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();

        assertThatThrownBy(() ->
                provider.getAuthenticatedUser(expiredToken)
        ).isInstanceOf(RuntimeException.class);
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                io.jsonwebtoken.io.Decoders.BASE64.decode(SECRET)
        );
    }
}