package com.apisentinel.automation.models;

import java.math.BigDecimal;

public record EmployeePayload(
        String firstName,
        String lastName,
        String email,
        String phone,
        String jobTitle,
        BigDecimal salary,
        String hireDate,
        String status,
        Long departmentId
) {}
