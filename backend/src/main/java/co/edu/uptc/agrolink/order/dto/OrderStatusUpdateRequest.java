package com.agrolink.order.dto;

import com.agrolink.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderStatusUpdateRequest(
        @NotNull OrderStatus newStatus,
        @Size(max = 500) String comment
) {}
