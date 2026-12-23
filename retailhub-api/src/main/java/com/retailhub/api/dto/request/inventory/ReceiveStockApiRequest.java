package com.retailhub.api.dto.request.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ReceiveStockApiRequest(
        @NotNull
        @Positive
        Long productId,

        @NotNull
        @Positive
        Long warehouseId,

        @Positive
        int quantity,

        @Size(max = 500)
        String reason
) {
}