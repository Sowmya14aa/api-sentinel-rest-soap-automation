package com.apisentinel.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
        @NotBlank(message = "Department code is required")
        @Size(min = 2, max = 20, message = "Department code must be between 2 and 20 characters")
        @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Department code must contain only uppercase letters, digits, hyphens, or underscores")
        String code,

        @NotBlank(message = "Department name is required")
        @Size(min = 2, max = 100, message = "Department name must be between 2 and 100 characters")
        String name,

        @Size(max = 120, message = "Location must not exceed 120 characters")
        String location
) {}
