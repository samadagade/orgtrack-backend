package com.example.bms.dto.company;

import java.time.Instant;

public record CompanyResponse(
    Long id,
    String name,
    Instant createdAt,
    Instant updatedAt
) {}
