package com.retailhub.api.dto.request.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "CategoryCreateApiRequest",
        description = "Request for creating a new product category"
)
public record CategoryCreateApiRequest(

        @Schema(
                description = "Category name",
                example = "Electronics",
                maxLength = 100
        )
        @NotBlank
        @Size(max = 100)
        String name,

        @Schema(
                description = "Category description",
                example = "Electronic devices and accessories",
                maxLength = 500
        )
        @Size(max = 500)
        String description

) {
}