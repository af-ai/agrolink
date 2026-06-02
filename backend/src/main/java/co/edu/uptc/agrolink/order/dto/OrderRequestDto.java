package com.agrolink.order.dto;

import com.agrolink.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrderRequestDto(
        Long id,
        Long farmerId,
        String farmerName,
        String farmerPhone,
        Long providerId,
        String providerName,
        Long productItemId,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal total,
        OrderStatus status,
        String notes,
        String whatsappUrl,
        OffsetDateTime createdAt
) {}
