package com.example.bms.dto.auth;

import com.example.bms.entity.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
    @NotBlank @Size(min = 3, max = 80) String username,
    @NotBlank @Size(min = 8, max = 120) String password,
    @NotNull Role role,
    Long companyId
) {}
