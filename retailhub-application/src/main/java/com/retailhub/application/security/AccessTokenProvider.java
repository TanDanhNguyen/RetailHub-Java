package com.retailhub.application.security;

import com.retailhub.application.dto.authentication.AuthenticatedUser;

import java.time.Instant;

public interface AccessTokenProvider {

    String generateToken(AuthenticatedUser user);

    boolean validateToken(String token);

    Instant getExpiration(String token);

    AuthenticatedUser getAuthenticatedUser(String token);
}