
package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.RefreshToken;
import com.retailhub.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class RefreshTokenMapper {

    public RefreshToken toDomain(RefreshTokenJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return RefreshToken.reconstitute(
                entity.getId(),
                entity.getUser().getId(),
                entity.getFamilyId(),
                entity.getTokenHash(),
                entity.getExpiresAt().toInstant(),
                toInstant(entity.getRevokedAt()),
                entity.getReplacedByTokenHash()
        );
    }

    public RefreshTokenJpaEntity toEntity(
            RefreshToken refreshToken,
            RefreshTokenJpaEntity entity
    ) {
        if (refreshToken == null) {
            throw new IllegalArgumentException("Refresh token must not be null");
        }

        if (entity == null) {
            entity = new RefreshTokenJpaEntity();
        }

        entity.setFamilyId(refreshToken.getFamilyId());
        entity.setTokenHash(refreshToken.getTokenHash());
        entity.setExpiresAt(toOffsetDateTime(refreshToken.getExpiresAt()));
        entity.setRevokedAt(toOffsetDateTime(refreshToken.getRevokedAt()));
        entity.setReplacedByTokenHash(refreshToken.getReplacedByTokenHash());

        return entity;
    }

    private Instant toInstant(OffsetDateTime value) {
        return value == null ? null : value.toInstant();
    }

    private OffsetDateTime toOffsetDateTime(Instant value) {
        return value == null
                ? null
                : value.atOffset(ZoneOffset.UTC);
    }
}
