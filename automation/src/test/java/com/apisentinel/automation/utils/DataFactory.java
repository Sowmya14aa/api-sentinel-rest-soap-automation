package com.apisentinel.automation.utils;

import com.apisentinel.automation.models.DepartmentPayload;
import com.apisentinel.automation.models.EmployeePayload;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class DataFactory {

    private DataFactory() {}

    public static String uniqueTag() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    public static EmployeePayload validEmployee(Long departmentId) {
        String tag = uniqueTag();
        return new EmployeePayload(
                "Test",
                "Employee" + tag.substring(0, 4),
                "qa." + tag + "@apisentinel.local",
                "+91" + String.format("%010d", Math.abs(tag.hashCode()) % 1_000_000_000L + 9_000_000_000L),
                "SDET Engineer",
                new BigDecimal("750000.00"),
                LocalDate.now().minusDays(30).toString(),
                "ACTIVE",
                departmentId
        );
    }

    public static EmployeePayload validEmployeeWithEmail(Long departmentId, String email) {
        String tag = uniqueTag();
        return new EmployeePayload(
                "Dup",
                "Check",
                email,
                "+91" + String.format("%010d", Math.abs(tag.hashCode()) % 1_000_000_000L + 9_000_000_000L),
                "QA Analyst",
                new BigDecimal("600000.00"),
                LocalDate.now().minusDays(15).toString(),
                "ACTIVE",
                departmentId
        );
    }

    public static DepartmentPayload validDepartment() {
        String tag = uniqueTag().toUpperCase().substring(0, 6);
        return new DepartmentPayload(
                "D" + tag,
                "QA Dept " + tag,
                "Hyderabad"
        );
    }
}
