package com.retailhub.api.dto.response;

public record HealthResponse(
        String application,
        String status,
        String version
) {}