package com.retailhub.infrastructure.security.jwt;

import com.retailhub.application.dto.authentication.AuthenticatedUser;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JwtAccessTokenProviderTest {

    private static final String SECRET =
            Encoders.BASE64.encode(
                    "RetailHub-Test-Secret-Key-32-Bytes-Minimum"
                            .getBytes(StandardCharsets.UTF_8)
            );

    private JwtAccessTokenProvider tokenProvider;
    private SecretKey signingKey;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties(
                SECRET,
                900_000,
                604_800_000
        );

        tokenProvider = new JwtAccessTokenProvider(properties);

        signingKey = Keys.hmacShaKeyFor(
                io.jsonwebtoken.io.Decoders.BASE64.decode(SECRET)
        );
    }

    @Test
    void shouldValidateValidToken() {
        String token = createValidToken();

        assertTrue(tokenProvider.validateToken(token));
    }

    @Test
    void shouldRejectNullToken() {
        assertFalse(tokenProvider.validateToken(null));
    }

    @Test
    void shouldRejectBlankToken() {
        assertFalse(tokenProvider.validateToken(" "));
    }

    @Test
    void shouldRejectMalformedToken() {
        assertFalse(tokenProvider.validateToken("not-a-jwt"));
    }

    @Test
    void shouldRejectExpiredToken() {
        Instant now = Instant.now();

        String token = Jwts.builder()
                .subject("testuser")
                .issuedAt(Date.from(now.minusSeconds(120)))
                .expiration(Date.from(now.minusSeconds(60)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();

        assertFalse(tokenProvider.validateToken(token));
    }

    @Test
    void shouldRejectTokenSignedWithDifferentSecret() {
        SecretKey anotherKey = Keys.hmacShaKeyFor(
                "Another-Test-Secret-Key-32-Bytes-Minimum"
                        .getBytes(StandardCharsets.UTF_8)
        );

        Instant now = Instant.now();

        String token = Jwts.builder()
                .subject("testuser")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(300)))
                .signWith(anotherKey, Jwts.SIG.HS256)
                .compact();

        assertFalse(tokenProvider.validateToken(token));
    }

    @Test
    void shouldRejectTokenWithMissingUserClaims() {
        Instant now = Instant.now();

        String token = Jwts.builder()
                .subject("testuser")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(300)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();

        assertFalse(tokenProvider.validateToken(token));
    }

    @Test
    void shouldRejectTamperedToken() {
        String token = createValidToken();

        int signatureStart = token.lastIndexOf('.') + 1;
        int tamperIndex = signatureStart + 5;

        char original = token.charAt(tamperIndex);
        char replacement = original == 'a' ? 'b' : 'a';

        String tamperedToken = token.substring(0, tamperIndex)
                + replacement
                + token.substring(tamperIndex + 1);

        assertFalse(tokenProvider.validateToken(tamperedToken));
    }

    private String createValidToken() {
        AuthenticatedUser user = new AuthenticatedUser(
                1L,
                "testuser",
                "testuser@example.com",
                "Test User",
                Set.of("STAFF")
        );

        return tokenProvider.generateToken(user);
    }
}