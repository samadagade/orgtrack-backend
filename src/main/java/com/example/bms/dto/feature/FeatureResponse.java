package com.example.bms.dto.feature;

import com.example.bms.entity.enums.PricingType;

import java.math.BigDecimal;
import java.time.Instant;

public record FeatureResponse(
    Long id,
    String name,
    Long companyId,
    Long projectId,
    PricingType pricingType,
    BigDecimal fixedPrice,
    BigDecimal hourlyRate,
    BigDecimal hours,
    Instant createdAt,
    Instant updatedAt
) {}
