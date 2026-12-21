package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.repository.RefreshTokenRepository;
import com.retailhub.domain.entity.RefreshToken;
import com.retailhub.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import com.retailhub.infrastructure.persistence.entity.UserJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.RefreshTokenMapper;
import com.retailhub.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import com.retailhub.infrastructure.persistence.repository.UserJpaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository refreshTokenJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final RefreshTokenMapper mapper;

    public RefreshTokenRepositoryAdapter(
            RefreshTokenJpaRepository refreshTokenJpaRepository,
            UserJpaRepository userJpaRepository,
            RefreshTokenMapper mapper
    ) {
        this.refreshTokenJpaRepository = refreshTokenJpaRepository;
        this.userJpaRepository = userJpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenJpaEntity entity;

        if (refreshToken.isPersisted()) {
            entity = refreshTokenJpaRepository.findById(refreshToken.getId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Refresh token not found: " + refreshToken.getId()
                    ));
        } else {
            entity = new RefreshTokenJpaEntity();
        }

        UserJpaEntity user = userJpaRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found: " + refreshToken.getUserId()
                ));

        entity.setUser(user);
        mapper.toEntity(refreshToken, entity);

        RefreshTokenJpaEntity saved = refreshTokenJpaRepository.save(entity);

        return mapper.toDomain(saved);
    }

    @Override
    public java.util.Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return refreshTokenJpaRepository.findByTokenHash(tokenHash)
                .map(mapper::toDomain);
    }

    @Override
    public List<RefreshToken> findAllByFamilyId(UUID familyId) {
        return refreshTokenJpaRepository.findAllByFamilyId(familyId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void revokeAllByFamilyId(UUID familyId) {
        List<RefreshTokenJpaEntity> entities =
                refreshTokenJpaRepository.findAllByFamilyId(familyId);

        OffsetDateTime now = Instant.now().atOffset(ZoneOffset.UTC);

        entities.stream()
                .filter(entity -> entity.getRevokedAt() == null)
                .forEach(entity -> entity.setRevokedAt(now));
    }

    @Override
    @Transactional
    public Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash) {
        return refreshTokenJpaRepository.findByTokenHashForUpdate(tokenHash)
                .map(mapper::toDomain);
    }
}
