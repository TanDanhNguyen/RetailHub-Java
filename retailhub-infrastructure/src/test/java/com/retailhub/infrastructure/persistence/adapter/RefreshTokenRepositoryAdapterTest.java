
package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.domain.entity.RefreshToken;
import com.retailhub.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import com.retailhub.infrastructure.persistence.entity.UserJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.RefreshTokenMapper;
import com.retailhub.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import com.retailhub.infrastructure.persistence.repository.UserJpaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenRepositoryAdapterTest {

    @Mock
    private RefreshTokenJpaRepository refreshTokenJpaRepository;

    @Mock
    private UserJpaRepository userJpaRepository;

    @Mock
    private RefreshTokenMapper mapper;

    @InjectMocks
    private RefreshTokenRepositoryAdapter adapter;

    private UserJpaEntity userEntity;
    private RefreshToken refreshToken;
    private RefreshTokenJpaEntity tokenEntity;

    @BeforeEach
    void setUp() {
        userEntity = new UserJpaEntity();

        refreshToken = RefreshToken.reconstitute(
                null,
                1L,
                UUID.randomUUID(),
                "hashed-refresh-token",
                Instant.now().plusSeconds(604800),
                null,
                null
        );

        tokenEntity = new RefreshTokenJpaEntity();
    }

    @Test
    void shouldSaveNewRefreshToken() {
        when(userJpaRepository.findById(1L))
                .thenReturn(Optional.of(userEntity));

        when(refreshTokenJpaRepository.save(any(RefreshTokenJpaEntity.class)))
                .thenReturn(tokenEntity);

        when(mapper.toDomain(tokenEntity)).thenReturn(refreshToken);

        RefreshToken result = adapter.save(refreshToken);

        assertNotNull(result);
        verify(userJpaRepository).findById(1L);

        verify(mapper).toEntity(
                eq(refreshToken),
                argThat(entity -> userEntity.equals(entity.getUser()))
        );
        verify(refreshTokenJpaRepository).save(
                argThat(entity -> userEntity.equals(entity.getUser()))
        );
    }

    @Test
    void shouldThrowWhenUserDoesNotExist() {
        when(userJpaRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> adapter.save(refreshToken)
        );

        verify(refreshTokenJpaRepository, never()).save(any());
    }

    @Test
    void shouldFindRefreshTokenByHash() {
        when(refreshTokenJpaRepository.findByTokenHash("hashed-refresh-token"))
                .thenReturn(Optional.of(tokenEntity));

        when(mapper.toDomain(tokenEntity)).thenReturn(refreshToken);

        Optional<RefreshToken> result =
                adapter.findByTokenHash("hashed-refresh-token");

        assertTrue(result.isPresent());
        assertEquals(refreshToken, result.get());
    }

    @Test
    void shouldReturnAllTokensByFamilyId() {
        UUID familyId = UUID.randomUUID();

        when(refreshTokenJpaRepository.findAllByFamilyId(familyId))
                .thenReturn(List.of(tokenEntity));

        when(mapper.toDomain(tokenEntity)).thenReturn(refreshToken);

        List<RefreshToken> result = adapter.findAllByFamilyId(familyId);

        assertEquals(1, result.size());
    }

    @Test
    void shouldRevokeAllTokensInFamily() {
        UUID familyId = UUID.randomUUID();

        RefreshTokenJpaEntity activeToken = new RefreshTokenJpaEntity();
        RefreshTokenJpaEntity revokedToken = new RefreshTokenJpaEntity();

        when(refreshTokenJpaRepository.findAllByFamilyId(familyId))
                .thenReturn(List.of(activeToken, revokedToken));

        revokedToken.setRevokedAt(
                java.time.OffsetDateTime.now()
        );

        adapter.revokeAllByFamilyId(familyId);

        assertNotNull(activeToken.getRevokedAt());
        assertNotNull(revokedToken.getRevokedAt());
    }
}
