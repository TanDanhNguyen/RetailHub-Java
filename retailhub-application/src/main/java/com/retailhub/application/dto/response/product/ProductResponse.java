package com.retailhub.application.dto.response.product;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(
        name = "ProductResponse",
        description = "Product information returned by the API"
)
public record ProductResponse(

        @Schema(description = "Product ID", example = "101")
        Long id,

        @Schema(description = "Category ID", example = "1")
        Long categoryId,

        @Schema(description = "Product SKU", example = "IPHONE-15-128")
        String sku,

        @Schema(description = "Product name", example = "iPhone 15 128GB")
        String name,

        @Schema(description = "Product description", example = "Apple iPhone 15")
        String description,

        @Schema(description = "Product price", example = "999.99")
        BigDecimal price,

        @Schema(description = "Currency code", example = "USD")
        String currencyCode,

        @Schema(description = "Available stock quantity", example = "100")
        int stockQuantity,

        @Schema(description = "Whether the product is active", example = "true")
        boolean active

) {
}