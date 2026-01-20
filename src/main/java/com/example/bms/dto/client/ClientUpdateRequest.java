package com.example.bms.dto.client;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientUpdateRequest(
    @NotBlank @Size(max = 120) String name
) {}
