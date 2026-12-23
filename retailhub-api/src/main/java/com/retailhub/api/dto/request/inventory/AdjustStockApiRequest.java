package com.retailhub.api.dto.request.inventory;

import com.retailhub.api.validation.NotZero;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AdjustStockApiRequest(
        @NotNull @Positive Long productId,
        @NotNull @Positive Long warehouseId,
        @NotNull @NotZero Integer quantityChange,
        @Size(max = 500) String reason
) {}