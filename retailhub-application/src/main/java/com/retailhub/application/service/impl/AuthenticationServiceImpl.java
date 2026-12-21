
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
import com.retailhub.application.service.AuthenticationService;
import com.retailhub.domain.entity.RefreshToken;
import com.retailhub.domain.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final Duration REFRESH_TOKEN_TTL =
            Duration.ofDays(7);

    private static final String TOKEN_TYPE = "Bearer";

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordHasher passwordHasher;
    private final AccessTokenProvider accessTokenProvider;
    private final RefreshTokenGenerator refreshTokenGenerator;

    public AuthenticationServiceImpl(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordHasher passwordHasher,
            AccessTokenProvider accessTokenProvider,
            RefreshTokenGenerator refreshTokenGenerator
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordHasher = passwordHasher;
        this.accessTokenProvider = accessTokenProvider;
        this.refreshTokenGenerator = refreshTokenGenerator;
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        if (request == null
                || request.usernameOrEmail() == null
                || request.usernameOrEmail().isBlank()
                || request.password() == null
                || request.password().isBlank()) {
            throw new AuthenticationException(
                    "Invalid username/email or password"
            );
        }

        String identifier = request.usernameOrEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = findUser(identifier)
                .orElseThrow(() -> new AuthenticationException(
                        "Invalid username/email or password"
                ));

        if (!user.isActive()
                || !passwordHasher.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new AuthenticationException(
                    "Invalid username/email or password"
            );
        }

        return createLoginResponse(user, UUID.randomUUID());
    }

    @Override
    @Transactional(noRollbackFor = RefreshTokenReuseException.class)
    public LoginResponse refresh(RefreshTokenRequest request) {
        if (request == null
                || request.refreshToken() == null
                || request.refreshToken().isBlank()) {
            throw new AuthenticationException(
                    "Refresh token is required"
            );
        }

        String rawToken = request.refreshToken();
        String tokenHash = refreshTokenGenerator.hash(rawToken);

        RefreshToken currentToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new AuthenticationException(
                        "Invalid refresh token"
                ));

        Instant now = Instant.now();

        // Token was already rotated or revoked.
        // This indicates possible refresh token reuse.
        if (currentToken.isRevoked()) {
            refreshTokenRepository.revokeAllByFamilyId(
                    currentToken.getFamilyId()
            );

            throw new RefreshTokenReuseException(
                    "Refresh token reuse detected"
            );
        }

        if (currentToken.isExpired(now)) {
            throw new AuthenticationException(
                    "Refresh token has expired"
            );
        }

        User user = userRepository.findById(currentToken.getUserId())
                .orElseThrow(() -> new AuthenticationException(
                        "User account not found"
                ));

        if (!user.isActive()) {
            throw new AuthenticationException(
                    "User account is inactive"
            );
        }

        String newRawToken = refreshTokenGenerator.generate();
        String newTokenHash = refreshTokenGenerator.hash(newRawToken);

        // Revoke the old token and record its replacement.
        currentToken.rotate(newTokenHash, now);
        refreshTokenRepository.save(currentToken);

        // Create the replacement token in the same family.
        RefreshToken newToken = new RefreshToken(
                user.getId(),
                currentToken.getFamilyId(),
                newTokenHash,
                now.plus(REFRESH_TOKEN_TTL)
        );

        refreshTokenRepository.save(newToken);

        return createLoginResponse(user, newRawToken);
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        if (request == null
                || request.refreshToken() == null
                || request.refreshToken().isBlank()) {
            return;
        }

        String tokenHash = refreshTokenGenerator.hash(
                request.refreshToken()
        );

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElse(null);

        // Logout is idempotent.
        if (refreshToken == null || refreshToken.isRevoked()) {
            return;
        }

        refreshToken.revoke(Instant.now());
        refreshTokenRepository.save(refreshToken);
    }

    private java.util.Optional<User> findUser(String identifier) {
        if (identifier.contains("@")) {
            return userRepository.findByEmail(identifier);
        }

        return userRepository.findByUsername(identifier);
    }

    private LoginResponse createLoginResponse(
            User user,
            UUID familyId
    ) {
        String rawRefreshToken = refreshTokenGenerator.generate();
        String refreshTokenHash = refreshTokenGenerator.hash(
                rawRefreshToken
        );

        Instant now = Instant.now();

        RefreshToken refreshToken = new RefreshToken(
                user.getId(),
                familyId,
                refreshTokenHash,
                now.plus(REFRESH_TOKEN_TTL)
        );

        refreshTokenRepository.save(refreshToken);

        return createResponse(user, rawRefreshToken);
    }

    private LoginResponse createLoginResponse(
            User user,
            String rawRefreshToken
    ) {
        return createResponse(user, rawRefreshToken);
    }

    private LoginResponse createResponse(
            User user,
            String rawRefreshToken
    ) {
        Set<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getName())
                .collect(Collectors.toUnmodifiableSet());

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                roles
        );

        String accessToken = accessTokenProvider.generateToken(
                authenticatedUser
        );

        long expiresIn = Math.max(
                0,
                Duration.between(
                        Instant.now(),
                        accessTokenProvider.getExpiration(accessToken)
                ).toSeconds()
        );

        return new LoginResponse(
                accessToken,
                rawRefreshToken,
                TOKEN_TYPE,
                expiresIn
        );
    }
}
