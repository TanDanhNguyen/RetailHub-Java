package com.retailhub.application.dto.authentication;

public record LoginRequest(
        String usernameOrEmail,
        String password
) {
}