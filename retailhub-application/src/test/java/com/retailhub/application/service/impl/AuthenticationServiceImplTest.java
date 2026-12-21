
package com.retailhub.application.service.impl;

import com.retailhub.application.dto.authentication.AuthenticatedUser;
import com.retailhub.application.dto.authentication.LoginRequest;
import com.retailhub.application.dto.authentication.LoginResponse;
import com.retailhub.application.dto.authentication.RefreshTokenRequest;
import com.retailhub.application.exception.AuthenticationException;
import com.retailhub.application.exception.RefreshTokenReuseException;
import com.retailhub.application.port.output.repository.UserRepository;
import com.retailhub.application.repository.RefreshTokenRepository;

import com.retailhub.application.security.AccessTokenProvider;
import com.retailhub.application.security.PasswordHasher;
import com.retailhub.application.security.RefreshTokenGenerator;
import com.retailhub.domain.entity.RefreshToken;
import com.retailhub.domain.entity.Role;
import com.retailhub.domain.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @Mock
    private AccessTokenProvider accessTokenProvider;

    @Mock
    private RefreshTokenGenerator refreshTokenGenerator;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    private User user;

    @BeforeEach
    void setUp() {
        Role staff = Role.reconstitute(
                3L,
                "STAFF",
                "Store staff"
        );

        user = User.reconstitute(
                1L,
                "testuser",
                "test@example.com",
                "hashed-password",
                "Test User",
                true,
                Set.of(staff)
        );
    }

    private void stubTokenIssuance() {
        when(refreshTokenGenerator.generate())
                .thenReturn("raw-refresh-token");
        when(refreshTokenGenerator.hash("raw-refresh-token"))
                .thenReturn("hashed-refresh-token");
        when(accessTokenProvider.generateToken(any()))
                .thenReturn("jwt-access-token");
        when(accessTokenProvider.getExpiration("jwt-access-token"))
                .thenReturn(Instant.now().plusSeconds(900));
    }

    @Test
    void shouldLoginSuccessfullyWithUsername() {
        // Arrange
        stubTokenIssuance();

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));
        when(passwordHasher.matches("password", "hashed-password"))
                .thenReturn(true);

        // Act
        LoginResponse response = authenticationService.login(
                new LoginRequest("testuser", "password")
        );

        // Assert response
        assertNotNull(response);
        assertEquals("jwt-access-token", response.accessToken());
        assertEquals("raw-refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());

        // Verify & assert side effect
        ArgumentCaptor<RefreshToken> tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());

        RefreshToken savedToken = tokenCaptor.getValue();
        assertEquals("hashed-refresh-token", savedToken.getTokenHash());
        assertEquals(user.getId(), savedToken.getUserId());
    }

    @Test
    void shouldLoginSuccessfullyWithEmail() {

        // Arrange
        stubTokenIssuance();

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordHasher.matches("password", "hashed-password"))
                .thenReturn(true);

        LoginResponse response = authenticationService.login(
                new LoginRequest("test@example.com", "password")
        );

        assertEquals("jwt-access-token", response.accessToken());
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void shouldRejectInvalidPassword() {

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(passwordHasher.matches("wrong", "hashed-password"))
                .thenReturn(false);

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(
                        new LoginRequest("testuser", "wrong")
                )
        );

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void shouldRejectInactiveUser() {
        User inactiveUser = User.reconstitute(
                2L,
                "inactive",
                "inactive@example.com",
                "hashed-password",
                "Inactive User",
                false,
                Set.of()
        );

        when(userRepository.findByUsername("inactive"))
                .thenReturn(Optional.of(inactiveUser));

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(
                        new LoginRequest("inactive", "password")
                )
        );

        verify(passwordHasher, never()).matches(any(), any());
    }

    @Test
    void shouldRefreshTokenSuccessfully() {
        UUID familyId = UUID.randomUUID();

        RefreshToken oldToken = new RefreshToken(
                1L,
                familyId,
                "hashed-refresh-token",
                Instant.now().plusSeconds(604800)
        );

        when(refreshTokenGenerator.hash("raw-refresh-token"))
                .thenReturn("hashed-refresh-token");

        when(refreshTokenRepository.findByTokenHashForUpdate(
                "hashed-refresh-token"
        )).thenReturn(Optional.of(oldToken));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(refreshTokenGenerator.generate())
                .thenReturn("new-refresh-token");

        when(refreshTokenGenerator.hash("new-refresh-token"))
                .thenReturn("new-refresh-token-hash");

        when(accessTokenProvider.generateToken(any(AuthenticatedUser.class)))
                .thenReturn("jwt-access-token");

        when(accessTokenProvider.getExpiration("jwt-access-token"))
                .thenReturn(Instant.now().plusSeconds(900));

        LoginResponse response = authenticationService.refresh(
                new RefreshTokenRequest("raw-refresh-token")
        );

        assertEquals("jwt-access-token", response.accessToken());
        assertEquals("new-refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertTrue(oldToken.isRevoked());

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository, times(2)).save(captor.capture());

        List<RefreshToken> savedTokens = captor.getAllValues();
        assertTrue(savedTokens.stream().anyMatch(t -> t == oldToken && t.isRevoked()));
        assertTrue(savedTokens.stream().anyMatch(t ->
                t != oldToken
                        && "new-refresh-token-hash".equals(t.getTokenHash())
                        && familyId.equals(t.getFamilyId())
        ));
    }

    @Test
    void shouldRejectExpiredRefreshToken() {
        RefreshToken expiredToken = new RefreshToken(
                1L,
                UUID.randomUUID(),
                "hashed-refresh-token",
                Instant.now().minusSeconds(60)
        );

        when(refreshTokenGenerator.hash("raw-refresh-token"))
                .thenReturn("hashed-refresh-token");

        when(refreshTokenRepository.findByTokenHashForUpdate(
                "hashed-refresh-token"
        )).thenReturn(Optional.of(expiredToken));

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.refresh(
                        new RefreshTokenRequest("raw-refresh-token")
                )
        );

        verify(userRepository, never()).findById(any());
        verify(refreshTokenRepository, never())
                .save(any(RefreshToken.class));
    }

    @Test
    void shouldDetectRefreshTokenReuseAndRevokeFamily() {
        UUID familyId = UUID.randomUUID();

        RefreshToken revokedToken = RefreshToken.reconstitute(
                10L,
                1L,
                familyId,
                "hashed-refresh-token",
                Instant.now().plusSeconds(604800),
                Instant.now().minusSeconds(60),
                "replacement-token-hash"
        );

        when(refreshTokenGenerator.hash("raw-refresh-token"))
                .thenReturn("hashed-refresh-token");

        when(refreshTokenRepository.findByTokenHashForUpdate(
                "hashed-refresh-token"
        )).thenReturn(Optional.of(revokedToken));

        assertThrows(
                RefreshTokenReuseException.class,
                () -> authenticationService.refresh(
                        new RefreshTokenRequest("raw-refresh-token")
                )
        );

        verify(refreshTokenRepository)
                .revokeAllByFamilyId(familyId);

        verify(refreshTokenRepository, never())
                .save(any(RefreshToken.class));
    }

    @Test
    void shouldLogoutSuccessfully() {
        RefreshToken token = new RefreshToken(
                1L,
                UUID.randomUUID(),
                "hashed-refresh-token",
                Instant.now().plusSeconds(604800)
        );

        when(refreshTokenGenerator.hash("raw-refresh-token"))
                .thenReturn("hashed-refresh-token");

        when(refreshTokenRepository.findByTokenHashForUpdate(
                "hashed-refresh-token"
        )).thenReturn(Optional.of(token));

        authenticationService.logout(
                new RefreshTokenRequest("raw-refresh-token")
        );

        assertTrue(token.isRevoked());

        verify(refreshTokenRepository).save(token);
    }

    @Test
    void shouldIgnoreLogoutWhenTokenDoesNotExist() {
        // Arrange
        when(refreshTokenGenerator.hash("raw-refresh-token"))
                .thenReturn("hashed-refresh-token");

        when(refreshTokenRepository.findByTokenHashForUpdate("hashed-refresh-token"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertDoesNotThrow(() ->
                authenticationService.logout(
                        new RefreshTokenRequest("raw-refresh-token")
                )
        );

        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }


}
