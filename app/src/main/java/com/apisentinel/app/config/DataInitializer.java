package com.apisentinel.app.config;

import com.apisentinel.app.entity.Department;
import com.apisentinel.app.entity.Employee;
import com.apisentinel.app.entity.EmployeeStatus;
import com.apisentinel.app.entity.Role;
import com.apisentinel.app.entity.UserAccount;
import com.apisentinel.app.repository.DepartmentRepository;
import com.apisentinel.app.repository.EmployeeRepository;
import com.apisentinel.app.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserAccountRepository userRepo;
    private final DepartmentRepository departmentRepo;
    private final EmployeeRepository employeeRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @Value("${app.seed.admin-email:admin@apisentinel.local}")
    private String adminEmail;

    @Value("${app.seed.admin-password:Admin@12345}")
    private String adminPassword;

    @Value("${app.seed.user-email:user@apisentinel.local}")
    private String userEmail;

    @Value("${app.seed.user-password:User@12345}")
    private String userPassword;

    public DataInitializer(
            UserAccountRepository userRepo,
            DepartmentRepository departmentRepo,
            EmployeeRepository employeeRepo,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepo = userRepo;
        this.departmentRepo = departmentRepo;
        this.employeeRepo = employeeRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }

        if (!userRepo.existsByEmailIgnoreCase(adminEmail)) {
            userRepo.save(new UserAccount(adminEmail, "Sentinel Admin", passwordEncoder.encode(adminPassword), Role.ADMIN));
        }
        if (!userRepo.existsByEmailIgnoreCase(userEmail)) {
            userRepo.save(new UserAccount(userEmail, "Sentinel Viewer", passwordEncoder.encode(userPassword), Role.USER));
        }

        if (departmentRepo.count() == 0) {
            Department eng = departmentRepo.save(new Department("ENG", "Engineering", "Bengaluru"));
            Department qa = departmentRepo.save(new Department("QA", "Quality Assurance", "Hyderabad"));
            Department hr = departmentRepo.save(new Department("HR", "Human Resources", "Chennai"));
            Department fin = departmentRepo.save(new Department("FIN", "Finance", "Mumbai"));

            saveEmployee("Aarav", "Sharma", "aarav.sharma@apisentinel.local", "+919876543210",
                    "Backend Developer", "950000.00", LocalDate.of(2024, 6, 15), EmployeeStatus.ACTIVE, eng);
            saveEmployee("Priya", "Nair", "priya.nair@apisentinel.local", "+919876543211",
                    "Senior Software Engineer", "1350000.00", LocalDate.of(2023, 3, 10), EmployeeStatus.ACTIVE, eng);
            saveEmployee("Rohan", "Verma", "rohan.verma@apisentinel.local", "+919876543212",
                    "QA Automation Engineer", "820000.00", LocalDate.of(2024, 8, 1), EmployeeStatus.ACTIVE, qa);
            saveEmployee("Meera", "Iyer", "meera.iyer@apisentinel.local", "+919876543213",
                    "SDET Lead", "1450000.00", LocalDate.of(2022, 11, 20), EmployeeStatus.ACTIVE, qa);
            saveEmployee("Karthik", "Reddy", "karthik.reddy@apisentinel.local", "+919876543214",
                    "HR Business Partner", "700000.00", LocalDate.of(2024, 1, 8), EmployeeStatus.ON_LEAVE, hr);
            saveEmployee("Ananya", "Desai", "ananya.desai@apisentinel.local", "+919876543215",
                    "Financial Analyst", "880000.00", LocalDate.of(2023, 9, 5), EmployeeStatus.INACTIVE, fin);
        }
    }

    private void saveEmployee(
            String firstName, String lastName, String email, String phone,
            String jobTitle, String salary, LocalDate hireDate, EmployeeStatus status, Department dept
    ) {
        if (!employeeRepo.existsByEmailIgnoreCase(email)) {
            Employee e = new Employee();
            e.setFirstName(firstName);
            e.setLastName(lastName);
            e.setEmail(email);
            e.setPhone(phone);
            e.setJobTitle(jobTitle);
            e.setSalary(new BigDecimal(salary));
            e.setHireDate(hireDate);
            e.setStatus(status);
            e.setDepartment(dept);
            employeeRepo.save(e);
        }
    }
}
