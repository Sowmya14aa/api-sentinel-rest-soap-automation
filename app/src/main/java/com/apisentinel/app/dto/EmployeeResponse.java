package com.apisentinel.app.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String jobTitle,
        BigDecimal salary,
        LocalDate hireDate,
        String status,
        Long departmentId,
        String departmentName,
        Instant createdAt,
        Instant updatedAt
) {}
