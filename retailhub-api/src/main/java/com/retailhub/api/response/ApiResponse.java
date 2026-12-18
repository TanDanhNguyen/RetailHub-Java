package com.retailhub.api.response;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(
        name = "ApiResponse",
        description = "Standard API success response"
)
public record ApiResponse<T>(

        @Schema(example = "true")
        boolean success,

        @Schema(example = "Product retrieved successfully")
        String message,

        @Schema(description = "Response payload")
        T data,

        @Schema(
                type = "string",
                format = "date-time",
                example = "2026-12-18T09:30:00Z"
        )
        Instant timestamp
) {

    public static <T> ApiResponse<T> success(
            String message,
            T data
    ) {
        return new ApiResponse<>(
                true,
                message,
                data,
                Instant.now()
        );
    }
}
