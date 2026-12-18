package com.retailhub.api.dto.request.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "CategoryUpdateApiRequest",
        description = "Request for updating an existing product category"
)
public record CategoryUpdateApiRequest(

        @Schema(
                description = "Updated category name",
                example = "Home Appliances",
                maxLength = 100
        )
        @NotBlank
        @Size(max = 100)
        String name,

        @Schema(
                description = "Updated category description",
                example = "Household electrical appliances",
                maxLength = 500
        )
        @Size(max = 500)
        String description

) {
}