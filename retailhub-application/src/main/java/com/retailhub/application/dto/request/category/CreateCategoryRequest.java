package com.retailhub.application.dto.request.category;

public record CreateCategoryRequest(
        String name,
        String description
) {
}