package com.apisentinel.app.service;

import com.apisentinel.app.dto.EmployeeRequest;
import com.apisentinel.app.dto.EmployeeResponse;
import com.apisentinel.app.dto.PagedResponse;
import com.apisentinel.app.entity.Department;
import com.apisentinel.app.entity.Employee;
import com.apisentinel.app.entity.EmployeeStatus;
import com.apisentinel.app.exception.BadRequestException;
import com.apisentinel.app.exception.DuplicateResourceException;
import com.apisentinel.app.exception.ResourceNotFoundException;
import com.apisentinel.app.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class EmployeeService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "firstName", "lastName", "email", "jobTitle", "salary", "hireDate", "status"
    );

    private final EmployeeRepository employeeRepo;
    private final DepartmentService departmentService;

    public EmployeeService(EmployeeRepository employeeRepo, DepartmentService departmentService) {
        this.employeeRepo = employeeRepo;
        this.departmentService = departmentService;
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        String email = request.email().trim().toLowerCase();
        if (employeeRepo.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Employee email already exists: " + email);
        }
        Department department = departmentService.findEntityById(request.departmentId());

        Employee employee = new Employee();
        applyRequest(employee, request, email, department);
        return toResponse(employeeRepo.save(employee));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findByEmailOrNull(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return employeeRepo.findByEmailIgnoreCase(email.trim())
                .map(this::toResponse)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public PagedResponse<EmployeeResponse> list(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Long departmentId,
            EmployeeStatus status,
            String search
    ) {
        if (page < 0) {
            throw new BadRequestException("Page index must be 0 or greater");
        }
        if (size < 1 || size > 100) {
            throw new BadRequestException("Page size must be between 1 and 100");
        }
        String resolvedSortBy = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(resolvedSortBy)) {
            throw new BadRequestException("Unsupported sort field: " + resolvedSortBy);
        }
        String resolvedDir = (sortDir == null || sortDir.isBlank()) ? "asc" : sortDir.trim().toLowerCase();
        if (!resolvedDir.equals("asc") && !resolvedDir.equals("desc")) {
            throw new BadRequestException("sortDir must be 'asc' or 'desc'");
        }

        Sort sort = resolvedDir.equals("desc")
                ? Sort.by(resolvedSortBy).descending()
                : Sort.by(resolvedSortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();

        Page<Employee> result = employeeRepo.searchEmployees(departmentId, status, cleanSearch, pageable);
        List<EmployeeResponse> items = result.getContent().stream().map(this::toResponse).toList();

        return new PagedResponse<>(
                items,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast(),
                resolvedSortBy,
                resolvedDir
        );
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> listByDepartment(Long departmentId) {
        departmentService.findEntityById(departmentId);
        return employeeRepo.findByDepartmentIdOrderByIdAsc(departmentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee existing = findEntityById(id);
        String email = request.email().trim().toLowerCase();
        if (employeeRepo.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Employee email already exists: " + email);
        }
        Department department = departmentService.findEntityById(request.departmentId());
        applyRequest(existing, request, email, department);
        return toResponse(employeeRepo.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        Employee existing = findEntityById(id);
        employeeRepo.delete(existing);
    }

    private Employee findEntityById(Long id) {
        return employeeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private void applyRequest(Employee employee, EmployeeRequest request, String normalizedEmail, Department department) {
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(normalizedEmail);
        employee.setPhone(request.phone().trim());
        employee.setJobTitle(request.jobTitle().trim());
        employee.setSalary(request.salary());
        employee.setHireDate(request.hireDate());
        employee.setStatus(request.status() != null ? request.status() : EmployeeStatus.ACTIVE);
        employee.setDepartment(department);
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(
                e.getId(),
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                e.getPhone(),
                e.getJobTitle(),
                e.getSalary(),
                e.getHireDate(),
                e.getStatus().name(),
                e.getDepartment().getId(),
                e.getDepartment().getName(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
