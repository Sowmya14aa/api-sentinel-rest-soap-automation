package com.apisentinel.app.dto;

import java.time.Instant;

public record DepartmentResponse(
        Long id,
        String code,
        String name,
        String location,
        long employeeCount,
        Instant createdAt
) {}
