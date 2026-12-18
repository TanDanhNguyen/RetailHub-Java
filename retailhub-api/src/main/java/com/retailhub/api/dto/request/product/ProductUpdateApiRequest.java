package com.retailhub.api.dto.request.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(
        name = "ProductUpdateApiRequest",
        description = "Request for updating an existing product"
)
public record ProductUpdateApiRequest(

        @Schema(description = "ID of the product category", example = "1")
        @NotNull
        @Positive
        Long categoryId,

        @Schema(description = "Updated product name", example = "iPhone 15 256GB")
        @NotBlank
        @Size(max = 200)
        String name,

        @Schema(description = "Updated product description", example = "256GB storage")
        @Size(max = 1000)
        String description,

        @Schema(
                description = "Updated product price. Must be greater than zero",
                example = "1099.99",
                minimum = "0",
                exclusiveMinimum = true
        )
        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal price,

        @Schema(
                description = "Three-character ISO currency code",
                example = "USD",
                minLength = 3,
                maxLength = 3
        )
        @NotBlank
        @Size(min = 3, max = 3)
        String currencyCode,

        @Schema(
                description = "Updated stock quantity. Must be zero or greater",
                example = "80",
                minimum = "0"
        )
        @PositiveOrZero
        int stockQuantity

) {
}