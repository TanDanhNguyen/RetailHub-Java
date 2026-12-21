package com.retailhub.application.dto.authentication;

public record LogoutRequest(
        String refreshToken
) {
}