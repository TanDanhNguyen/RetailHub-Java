
package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.port.output.repository.RoleRepository;
import com.retailhub.application.port.output.repository.UserRepository;
import com.retailhub.domain.entity.RefreshToken;
import com.retailhub.domain.entity.Role;
import com.retailhub.domain.entity.User;
import com.retailhub.infrastructure.InfrastructureTestApplication;
import com.retailhub.infrastructure.persistence.repository.UserJpaRepository;

import com.retailhub.application.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@Transactional
class RefreshTokenRepositoryAdapterIntegrationTest {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserJpaRepository userJpaRepository;

    private User user;

    @BeforeEach
    void setUp() {
        Role staff = roleRepository.findByName("STAFF")
                .orElseThrow();

        user = new User(
                "refresh_test_user",
                "refresh_test@example.com",
                "test-password-hash",
                "Refresh Test User"
        );

        user.assignRole(staff);
        user = userRepository.save(user);
    }

    @Test
    void shouldSaveAndFindRefreshTokenByHash() {
        UUID familyId = UUID.randomUUID();

        RefreshToken token = new RefreshToken(
                user.getId(),
                familyId,
                "refresh-token-hash-001",
                Instant.now().plusSeconds(604800)
        );

        RefreshToken saved = refreshTokenRepository.save(token);

        assertNotNull(saved.getId());
        assertEquals(
                "refresh-token-hash-001",
                refreshTokenRepository
                        .findByTokenHash("refresh-token-hash-001")
                        .orElseThrow()
                        .getTokenHash()
        );
    }

    @Test
    void shouldFindAllTokensByFamilyId() {
        UUID familyId = UUID.randomUUID();

        refreshTokenRepository.save(new RefreshToken(
                user.getId(),
                familyId,
                "refresh-token-hash-002",
                Instant.now().plusSeconds(604800)
        ));

        refreshTokenRepository.save(new RefreshToken(
                user.getId(),
                familyId,
                "refresh-token-hash-003",
                Instant.now().plusSeconds(604800)
        ));

        assertEquals(
                2,
                refreshTokenRepository.findAllByFamilyId(familyId).size()
        );
    }

    @Test
    void shouldRevokeAllTokensInFamily() {
        UUID familyId = UUID.randomUUID();

        refreshTokenRepository.save(new RefreshToken(
                user.getId(),
                familyId,
                "refresh-token-hash-004",
                Instant.now().plusSeconds(604800)
        ));

        refreshTokenRepository.save(new RefreshToken(
                user.getId(),
                familyId,
                "refresh-token-hash-005",
                Instant.now().plusSeconds(604800)
        ));

        refreshTokenRepository.revokeAllByFamilyId(familyId);

        assertTrue(
                refreshTokenRepository.findAllByFamilyId(familyId)
                        .stream()
                        .allMatch(RefreshToken::isRevoked)
        );
    }

    @Test
    void shouldPersistRevokedAtAfterTransactionFlush() {
        UUID familyId = UUID.randomUUID();

        refreshTokenRepository.save(new RefreshToken(
                user.getId(),
                familyId,
                "refresh-token-hash-006",
                Instant.now().plusSeconds(604800)
        ));

        refreshTokenRepository.revokeAllByFamilyId(familyId);

        userJpaRepository.flush();

        assertTrue(
                refreshTokenRepository.findAllByFamilyId(familyId)
                        .getFirst()
                        .isRevoked()
        );
    }
}
