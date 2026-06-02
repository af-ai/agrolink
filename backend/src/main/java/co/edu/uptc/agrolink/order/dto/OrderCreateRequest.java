package com.agrolink.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record OrderCreateRequest(
        @NotNull Long productItemId,
        @NotNull @Positive Integer quantity,
        @Size(max = 1000) String notes
) {}
