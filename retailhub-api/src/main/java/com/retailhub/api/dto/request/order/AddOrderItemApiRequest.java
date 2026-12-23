package com.retailhub.api.dto.request.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddOrderItemApiRequest(
        @NotNull
        @Positive
        Long productId,

        @Positive
        int quantity
) {}