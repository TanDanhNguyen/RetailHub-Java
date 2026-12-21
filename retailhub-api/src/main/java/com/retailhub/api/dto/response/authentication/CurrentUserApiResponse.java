package com.retailhub.api.dto.response.authentication;

import java.util.Set;

public record CurrentUserApiResponse(
        Long userId,
        String username,
        String email,
        String fullName,
        Set<String> roles
) {
    public CurrentUserApiResponse {
        roles = Set.copyOf(roles);
    }
}