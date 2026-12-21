package com.retailhub.application.repository;

import com.retailhub.domain.entity.RefreshToken;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findAllByFamilyId(UUID familyId);

    void revokeAllByFamilyId(UUID familyId);

    Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash);
}