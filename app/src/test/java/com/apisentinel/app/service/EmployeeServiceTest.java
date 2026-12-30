package com.apisentinel.app.service;

import com.apisentinel.app.dto.EmployeeRequest;
import com.apisentinel.app.dto.EmployeeResponse;
import com.apisentinel.app.entity.Department;
import com.apisentinel.app.entity.Employee;
import com.apisentinel.app.entity.EmployeeStatus;
import com.apisentinel.app.exception.BadRequestException;
import com.apisentinel.app.exception.DuplicateResourceException;
import com.apisentinel.app.exception.ResourceNotFoundException;
import com.apisentinel.app.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepo;

    @Mock
    private DepartmentService departmentService;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createEmployeeDefaultsStatusToActive() {
        Department dept = new Department("ENG", "Engineering", "Bengaluru");
        dept.setId(1L);
        EmployeeRequest request = new EmployeeRequest(
                "Dev", "Patel", "DEV.PATEL@apisentinel.local", "+919999999999",
                "QA Engineer", new BigDecimal("650000.00"), LocalDate.of(2025, 1, 10), null, 1L
        );

        when(employeeRepo.existsByEmailIgnoreCase("dev.patel@apisentinel.local")).thenReturn(false);
        when(departmentService.findEntityById(1L)).thenReturn(dept);
        when(employeeRepo.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(42L);
            return e;
        });

        EmployeeResponse response = employeeService.create(request);

        assertEquals(42L, response.id());
        assertEquals("dev.patel@apisentinel.local", response.email());
        assertEquals("ACTIVE", response.status());
        assertEquals("Engineering", response.departmentName());
    }

    @Test
    void createEmployeeDuplicateEmailThrowsConflict() {
        EmployeeRequest request = new EmployeeRequest(
                "Dev", "Patel", "dup@apisentinel.local", "+919999999999",
                "QA Engineer", new BigDecimal("650000.00"), LocalDate.of(2025, 1, 10), EmployeeStatus.ACTIVE, 1L
        );
        when(employeeRepo.existsByEmailIgnoreCase("dup@apisentinel.local")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> employeeService.create(request));
        verify(employeeRepo, never()).save(any());
    }

    @Test
    void listRejectsUnsupportedSortField() {
        assertThrows(BadRequestException.class, () -> employeeService.list(0, 10, "passwordHash", "asc", null, null, null));
    }

    @Test
    void deleteMissingEmployeeThrowsNotFound() {
        when(employeeRepo.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> employeeService.delete(404L));
    }
}
