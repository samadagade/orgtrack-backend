package com.example.bms.dto.client;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClientCreateRequest(
    @NotBlank @Size(max = 120) String name,
    @NotNull Long companyId
) {}
