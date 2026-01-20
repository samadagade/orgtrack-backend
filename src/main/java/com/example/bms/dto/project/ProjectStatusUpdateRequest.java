package com.example.bms.dto.project;

import com.example.bms.entity.enums.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record ProjectStatusUpdateRequest(
    @NotNull ProjectStatus status
) {}
