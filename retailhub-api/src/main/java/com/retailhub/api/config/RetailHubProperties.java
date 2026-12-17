package com.retailhub.api.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "retailhub.application")
public record RetailHubProperties(

        @NotBlank(message = "Application name must not be blank")
        String name,

        @NotBlank(message = "Application version must not be blank")
        @Pattern(
                regexp = "^\\d+\\.\\d+\\.\\d+$",
                message = "Application version must follow x.y.z format"
        )
        String version,

        @NotBlank(message = "Application environment must not be blank")
        @Pattern(
                regexp = "^(local|development|test|prod)$",
                message = "Environment must be local, development, test or prod"
        )
        String environment
) {
}
