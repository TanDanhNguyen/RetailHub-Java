package com.retailhub.api.dto.request.authentication;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginApiRequest(

        @NotBlank(message = "Username or email is required")
        @Size(max = 255, message = "Username or email must not exceed 255 characters")
        String usernameOrEmail,

        @NotBlank(message = "Password is required")
        @Size(max = 128, message = "Password must not exceed 128 characters")
        String password

) {
}