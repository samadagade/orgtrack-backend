package com.example.bms.dto.client;

import java.time.Instant;

public record ClientResponse(
    Long id,
    String name,
    Long companyId,
    Instant createdAt,
    Instant updatedAt
) {}
