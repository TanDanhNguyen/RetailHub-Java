package com.retailhub.api.dto.response;

public record ApplicationInfoResponse(
        String name,
        String version,
        String environment,
        String activeProfile
) {}