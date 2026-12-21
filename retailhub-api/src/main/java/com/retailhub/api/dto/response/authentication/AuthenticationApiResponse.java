package com.retailhub.api.dto.response.authentication;

public record AuthenticationApiResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {
}