package com.apisentinel.app.repository;

import com.apisentinel.app.entity.Employee;
import com.apisentinel.app.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Employee> findByDepartmentIdOrderByIdAsc(Long departmentId);

    long countByDepartmentId(Long departmentId);

    @Query("""
            SELECT e FROM Employee e
            WHERE (:departmentId IS NULL OR e.department.id = :departmentId)
              AND (:status IS NULL OR e.status = :status)
              AND (:search IS NULL OR
                   LOWER(e.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(e.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Employee> searchEmployees(
            @Param("departmentId") Long departmentId,
            @Param("status") EmployeeStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}
