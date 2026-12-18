package com.retailhub.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Standard API error response")
public record ApiErrorResponse(

        @Schema(description = "Indicates whether the request succeeded", example = "false")
        boolean success,

        @Schema(description = "Error message", example = "Product not found")
        String message,

        @Schema(description = "HTTP status code", example = "404")
        int status,

        @Schema(description = "HTTP error reason", example = "Not Found")
        String error,

        @Schema(description = "Request path", example = "/api/v1/products/999")
        String path,

        @Schema(
                description = "Time when the error occurred",
                example = "2026-12-18T09:30:00Z"
        )
        Instant timestamp

) {
}