package com.retailhub.application.dto.request.category;

public record UpdateCategoryRequest(
        String name,
        String description
) {
}