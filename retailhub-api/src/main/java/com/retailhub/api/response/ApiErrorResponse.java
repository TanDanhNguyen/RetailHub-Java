package com.retailhub.api.response;

import java.time.Instant;

public record ApiErrorResponse(
        boolean success,
        String message,
        int status,
        String error,
        String path,
        Instant timestamp
) {
}
