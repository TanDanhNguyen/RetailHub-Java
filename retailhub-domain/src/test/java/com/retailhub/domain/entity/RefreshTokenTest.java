package com.retailhub.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RefreshTokenTest {

    private final Long userId = 1L;
    private final UUID familyId = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-12-19T03:00:00Z");
    private final Instant expiresAt = now.plusSeconds(604800);

    @Test
    void shouldCreateRefreshToken() {
        RefreshToken token = createToken();

        assertEquals(userId, token.getUserId());
        assertEquals(familyId, token.getFamilyId());
        assertEquals("token-hash", token.getTokenHash());
        assertEquals(expiresAt, token.getExpiresAt());
        assertFalse(token.isRevoked());
        assertTrue(token.isUsable(now));
    }

    @Test
    void shouldRejectInvalidUserId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RefreshToken(
                        0L, familyId, "hash", expiresAt
                )
        );
    }

    @Test
    void shouldRejectBlankTokenHash() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RefreshToken(
                        userId, familyId, " ", expiresAt
                )
        );
    }

    @Test
    void shouldDetectExpiredToken() {
        RefreshToken token = createToken();

        assertTrue(token.isExpired(expiresAt));
        assertFalse(token.isUsable(expiresAt));
    }

    @Test
    void shouldRotateToken() {
        RefreshToken token = createToken();
        String replacementHash = "replacement-hash";

        token.rotate(replacementHash, now);

        assertTrue(token.isRevoked());
        assertEquals(now, token.getRevokedAt());
        assertEquals(
                replacementHash,
                token.getReplacedByTokenHash()
        );
    }

    @Test
    void shouldNotRotateRevokedToken() {
        RefreshToken token = createToken();

        token.revoke(now);

        assertThrows(
                IllegalStateException.class,
                () -> token.rotate("replacement-hash", now)
        );
    }

    @Test
    void shouldRevokeTokenOnlyOnce() {
        RefreshToken token = createToken();

        token.revoke(now);
        token.revoke(now.plusSeconds(60));

        assertEquals(now, token.getRevokedAt());
    }

    @Test
    void shouldReconstitutePersistedToken() {
        RefreshToken token = RefreshToken.reconstitute(
                10L,
                userId,
                familyId,
                "token-hash",
                expiresAt,
                now,
                "replacement-hash"
        );

        assertEquals(10L, token.getId());
        assertTrue(token.isPersisted());
        assertTrue(token.isRevoked());
        assertEquals("replacement-hash", token.getReplacedByTokenHash());
    }

    private RefreshToken createToken() {
        return new RefreshToken(
                userId,
                familyId,
                "token-hash",
                expiresAt
        );
    }
}