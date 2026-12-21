package com.retailhub.domain.entity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class RefreshToken extends BaseEntity {

    private Long userId;
    private UUID familyId;
    private String tokenHash;
    private Instant expiresAt;
    private Instant revokedAt;
    private String replacedByTokenHash;

    protected RefreshToken() {
    }

    public RefreshToken(
            Long userId,
            UUID familyId,
            String tokenHash,
            Instant expiresAt
    ) {
        validateUserId(userId);
        setFamilyId(familyId);
        setTokenHash(tokenHash);
        setExpiresAt(expiresAt);

        this.userId = userId;
    }

    private RefreshToken(
            Long id,
            Long userId,
            UUID familyId,
            String tokenHash,
            Instant expiresAt,
            Instant revokedAt,
            String replacedByTokenHash
    ) {
        super(id);

        validateUserId(userId);
        setFamilyId(familyId);
        setTokenHash(tokenHash);
        setExpiresAt(expiresAt);

        this.userId = userId;
        this.revokedAt = revokedAt;
        this.replacedByTokenHash = replacedByTokenHash;
    }

    public static RefreshToken reconstitute(
            Long id,
            Long userId,
            UUID familyId,
            String tokenHash,
            Instant expiresAt,
            Instant revokedAt,
            String replacedByTokenHash
    ) {
        return new RefreshToken(
                id,
                userId,
                familyId,
                tokenHash,
                expiresAt,
                revokedAt,
                replacedByTokenHash
        );
    }

    public void rotate(String newTokenHash, Instant now) {
        Objects.requireNonNull(now, "Current time must not be null");

        if (!isUsable(now)) {
            throw new IllegalStateException(
                    "Refresh token is expired or revoked"
            );
        }

        if (newTokenHash == null || newTokenHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Replacement token hash must not be blank"
            );
        }

        if (newTokenHash.length() > 255) {
            throw new IllegalArgumentException(
                    "Replacement token hash must not exceed 255 characters"
            );
        }

        this.revokedAt = now;
        this.replacedByTokenHash = newTokenHash;
    }

    public void revoke(Instant now) {
        Objects.requireNonNull(now, "Revocation time must not be null");

        if (revokedAt == null) {
            this.revokedAt = now;
        }
    }

    public boolean isExpired(Instant now) {
        Objects.requireNonNull(now, "Current time must not be null");
        return !expiresAt.isAfter(now);
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isUsable(Instant now) {
        return !isRevoked() && !isExpired(now);
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "User ID must be greater than zero"
            );
        }
    }

    private void setFamilyId(UUID familyId) {
        this.familyId = Objects.requireNonNull(
                familyId,
                "Family ID must not be null"
        );
    }

    private void setTokenHash(String tokenHash) {
        if (tokenHash == null || tokenHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Token hash must not be blank"
            );
        }

        if (tokenHash.length() > 255) {
            throw new IllegalArgumentException(
                    "Token hash must not exceed 255 characters"
            );
        }

        this.tokenHash = tokenHash;
    }

    private void setExpiresAt(Instant expiresAt) {
        this.expiresAt = Objects.requireNonNull(
                expiresAt,
                "Expiration time must not be null"
        );
    }

    public Long getUserId() {
        return userId;
    }

    public UUID getFamilyId() {
        return familyId;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public String getReplacedByTokenHash() {
        return replacedByTokenHash;
    }
}