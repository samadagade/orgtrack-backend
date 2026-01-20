package com.example.bms.dto.feature;

import com.example.bms.entity.enums.PricingType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record FeatureCreateRequest(
    @NotBlank @Size(max = 180) String name,
    @NotNull Long projectId,
    @NotNull PricingType pricingType,
    @DecimalMin(value = "0.00", inclusive = true) BigDecimal fixedPrice,
    @DecimalMin(value = "0.00", inclusive = true) BigDecimal hourlyRate,
    @DecimalMin(value = "0.00", inclusive = true) BigDecimal hours
) {}
