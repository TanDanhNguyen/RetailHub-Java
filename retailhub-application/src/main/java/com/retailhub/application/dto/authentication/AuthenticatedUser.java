package com.retailhub.application.dto.authentication;

import java.util.Set;

public record AuthenticatedUser(
        Long userId,
        String username,
        String email,
        String fullName,
        Set<String> roles
) {
    public AuthenticatedUser {
        roles = Set.copyOf(roles);
    }
}