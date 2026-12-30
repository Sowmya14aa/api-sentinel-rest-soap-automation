package com.apisentinel.app.controller;

import com.apisentinel.app.dto.DepartmentRequest;
import com.apisentinel.app.dto.DepartmentResponse;
import com.apisentinel.app.dto.EmployeeResponse;
import com.apisentinel.app.service.DepartmentService;
import com.apisentinel.app.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@Tag(name = "Departments", description = "Department management and employee listing by department")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    public DepartmentController(DepartmentService departmentService, EmployeeService employeeService) {
        this.departmentService = departmentService;
        this.employeeService = employeeService;
    }

    @PostMapping
    @Operation(summary = "Create a new department (ADMIN only)")
    public ResponseEntity<DepartmentResponse> create(@Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID")
    public ResponseEntity<DepartmentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(departmentService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List all departments")
    public ResponseEntity<List<DepartmentResponse>> listAll() {
        return ResponseEntity.ok(departmentService.listAll());
    }

    @GetMapping("/{id}/employees")
    @Operation(summary = "Get all employees belonging to a department")
    public ResponseEntity<List<EmployeeResponse>> getEmployees(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.listByDepartment(id));
    }
}
