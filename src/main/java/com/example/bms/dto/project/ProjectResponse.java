package com.example.bms.dto.project;

import com.example.bms.entity.enums.ProjectStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record ProjectResponse(
    Long id,
    String name,
    Long companyId,
    Long clientId,
    ProjectStatus status,
    BigDecimal totalCost,
    Instant createdAt,
    Instant updatedAt
) {}
