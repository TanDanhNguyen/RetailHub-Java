package com.retailhub.api.dto.request.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateOrderApiRequest(
        @NotNull
        @Positive
        Long customerId,

        @Size(max = 500)
        String notes,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String currencyCode
) {}