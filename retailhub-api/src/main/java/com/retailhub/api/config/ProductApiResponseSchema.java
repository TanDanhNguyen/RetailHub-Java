package com.retailhub.api.config;

import com.retailhub.application.dto.response.product.ProductResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "ProductApiResponse")
public class ProductApiResponseSchema {

    @Schema(example = "true")
    public boolean success;

    @Schema(example = "Product retrieved successfully")
    public String message;

    @Schema(implementation = ProductResponse.class)
    public ProductResponse data;

    @Schema(
            type = "string",
            format = "date-time",
            example = "2026-12-18T09:30:00Z"
    )
    public Instant timestamp;
}