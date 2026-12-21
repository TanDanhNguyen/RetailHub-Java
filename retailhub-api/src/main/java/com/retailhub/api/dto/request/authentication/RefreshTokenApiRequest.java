package com.retailhub.api.dto.request.authentication;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenApiRequest(

        @NotBlank(message = "Refresh token is required")
        String refreshToken

) {
}