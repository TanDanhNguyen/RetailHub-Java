package com.retailhub.application.dto.response.category;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "CategoryResponse",
        description = "Category information returned by the API"
)
public record CategoryResponse(

        @Schema(description = "Category ID", example = "1")
        Long id,

        @Schema(description = "Category name", example = "Electronics")
        String name,

        @Schema(
                description = "Category description",
                example = "Electronic devices and accessories"
        )
        String description,

        @Schema(description = "Whether the category is active", example = "true")
        boolean active

) {
}