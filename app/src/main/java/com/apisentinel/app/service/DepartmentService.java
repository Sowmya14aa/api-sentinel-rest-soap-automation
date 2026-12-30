package com.apisentinel.app.service;

import com.apisentinel.app.dto.DepartmentRequest;
import com.apisentinel.app.dto.DepartmentResponse;
import com.apisentinel.app.entity.Department;
import com.apisentinel.app.exception.DuplicateResourceException;
import com.apisentinel.app.exception.ResourceNotFoundException;
import com.apisentinel.app.repository.DepartmentRepository;
import com.apisentinel.app.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepo;
    private final EmployeeRepository employeeRepo;

    public DepartmentService(DepartmentRepository departmentRepo, EmployeeRepository employeeRepo) {
        this.departmentRepo = departmentRepo;
        this.employeeRepo = employeeRepo;
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        String code = request.code().trim().toUpperCase();
        String name = request.name().trim();

        if (departmentRepo.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Department code already exists: " + code);
        }
        if (departmentRepo.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Department name already exists: " + name);
        }

        Department department = new Department(code, name, request.location() != null ? request.location().trim() : null);
        Department saved = departmentRepo.save(department);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getById(Long id) {
        Department department = findEntityById(id);
        return toResponse(department);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listAll() {
        return departmentRepo.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Department findEntityById(Long id) {
        return departmentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    private DepartmentResponse toResponse(Department department) {
        long count = employeeRepo.countByDepartmentId(department.getId());
        return new DepartmentResponse(
                department.getId(),
                department.getCode(),
                department.getName(),
                department.getLocation(),
                count,
                department.getCreatedAt()
        );
    }
}
