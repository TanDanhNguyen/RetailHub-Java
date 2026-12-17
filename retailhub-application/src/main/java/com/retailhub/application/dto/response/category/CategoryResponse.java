package com.retailhub.application.dto.response.category;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        boolean active
) {
}