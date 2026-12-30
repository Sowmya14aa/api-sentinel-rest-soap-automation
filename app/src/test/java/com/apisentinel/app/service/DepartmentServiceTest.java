package com.apisentinel.app.service;

import com.apisentinel.app.dto.DepartmentRequest;
import com.apisentinel.app.dto.DepartmentResponse;
import com.apisentinel.app.entity.Department;
import com.apisentinel.app.exception.DuplicateResourceException;
import com.apisentinel.app.exception.ResourceNotFoundException;
import com.apisentinel.app.repository.DepartmentRepository;
import com.apisentinel.app.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepo;

    @Mock
    private EmployeeRepository employeeRepo;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void createDepartmentNormalizesCodeToUppercase() {
        DepartmentRequest request = new DepartmentRequest("sec", "Security", "Pune");
        when(departmentRepo.existsByCodeIgnoreCase("SEC")).thenReturn(false);
        when(departmentRepo.existsByNameIgnoreCase("Security")).thenReturn(false);
        when(departmentRepo.save(any(Department.class))).thenAnswer(inv -> {
            Department d = inv.getArgument(0);
            d.setId(10L);
            return d;
        });
        when(employeeRepo.countByDepartmentId(10L)).thenReturn(0L);

        DepartmentResponse response = departmentService.create(request);

        assertEquals(10L, response.id());
        assertEquals("SEC", response.code());
        assertEquals("Security", response.name());
        assertEquals("Pune", response.location());
    }

    @Test
    void createDuplicateCodeThrowsConflict() {
        DepartmentRequest request = new DepartmentRequest("ENG", "Engineering New", "Delhi");
        when(departmentRepo.existsByCodeIgnoreCase("ENG")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> departmentService.create(request));
        verify(departmentRepo, never()).save(any());
    }

    @Test
    void getMissingDepartmentThrowsNotFound() {
        when(departmentRepo.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> departmentService.getById(999L));
    }
}
