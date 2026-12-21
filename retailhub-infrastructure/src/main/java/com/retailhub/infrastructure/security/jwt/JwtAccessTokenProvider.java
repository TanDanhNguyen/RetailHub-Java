package com.retailhub.infrastructure.security.jwt;

import com.retailhub.application.dto.authentication.AuthenticatedUser;
import com.retailhub.application.security.AccessTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtAccessTokenProvider implements AccessTokenProvider {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_FULL_NAME = "fullName";
    private static final String CLAIM_ROLES = "roles";

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtAccessTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;

        try {
            byte[] keyBytes = Decoders.BASE64.decode(
                    jwtProperties.secret()
            );

            this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        } catch (io.jsonwebtoken.io.DecodingException
                 | IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "JWT secret must be valid Base64 and contain at least 32 bytes",
                    exception
            );
        }
    }

    @Override
    public String generateToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        Instant expiration = now.plusMillis(jwtProperties.expiration());

        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_USER_ID, user.userId());
        claims.put(CLAIM_USERNAME, user.username());
        claims.put(CLAIM_EMAIL, user.email());
        claims.put(CLAIM_FULL_NAME, user.fullName());
        claims.put(CLAIM_ROLES, user.roles());

        return Jwts.builder()
                .claims(claims)
                .subject(user.username())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    @Override
    public boolean validateToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            Claims claims = parseClaims(token);
            toAuthenticatedUser(claims);
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    @Override
    public Instant getExpiration(String token) {
        return parseClaims(token)
                .getExpiration()
                .toInstant();
    }

    @Override
    public AuthenticatedUser getAuthenticatedUser(String token) {
        return toAuthenticatedUser(parseClaims(token));
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private AuthenticatedUser toAuthenticatedUser(Claims claims) {
        Number userId = claims.get(CLAIM_USER_ID, Number.class);
        String username = claims.get(CLAIM_USERNAME, String.class);
        String email = claims.get(CLAIM_EMAIL, String.class);
        String fullName = claims.get(CLAIM_FULL_NAME, String.class);

        List<?> roleClaims = claims.get(CLAIM_ROLES, List.class);

        if (userId == null
                || userId.longValue() <= 0
                || username == null || username.isBlank()
                || email == null || email.isBlank()
                || fullName == null || fullName.isBlank()
                || roleClaims == null) {
            throw new IllegalArgumentException(
                    "JWT does not contain valid user claims"
            );
        }

        Set<String> roles = roleClaims.stream()
                .map(role -> {
                    if (!(role instanceof String roleName)
                            || roleName.isBlank()) {
                        throw new IllegalArgumentException(
                                "JWT contains invalid role claim"
                        );
                    }
                    return roleName;
                })
                .collect(Collectors.toUnmodifiableSet());

        return new AuthenticatedUser(
                userId.longValue(),
                username,
                email,
                fullName,
                roles
        );
    }
}