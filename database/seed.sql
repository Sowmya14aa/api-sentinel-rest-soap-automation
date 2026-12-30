-- API Sentinel Reference Seed Data (Departments & Employees)
-- Note: Demo user_accounts are seeded automatically by DataInitializer using BCrypt
--       and env-configurable passwords (DEMO_ADMIN_PASSWORD, DEMO_USER_PASSWORD).

USE api_sentinel;

INSERT IGNORE INTO departments (code, name, location) VALUES
    ('ENG', 'Engineering', 'Bengaluru'),
    ('QA', 'Quality Assurance', 'Hyderabad'),
    ('HR', 'Human Resources', 'Chennai'),
    ('FIN', 'Finance', 'Mumbai');

INSERT IGNORE INTO employees (first_name, last_name, email, phone, job_title, salary, hire_date, status, department_id)
SELECT 'Aarav', 'Sharma', 'aarav.sharma@apisentinel.local', '+919876543210', 'Backend Developer', 950000.00, '2024-06-15', 'ACTIVE', id
FROM departments WHERE code = 'ENG';

INSERT IGNORE INTO employees (first_name, last_name, email, phone, job_title, salary, hire_date, status, department_id)
SELECT 'Priya', 'Nair', 'priya.nair@apisentinel.local', '+919876543211', 'Senior Software Engineer', 1350000.00, '2023-03-10', 'ACTIVE', id
FROM departments WHERE code = 'ENG';

INSERT IGNORE INTO employees (first_name, last_name, email, phone, job_title, salary, hire_date, status, department_id)
SELECT 'Rohan', 'Verma', 'rohan.verma@apisentinel.local', '+919876543212', 'QA Automation Engineer', 820000.00, '2024-08-01', 'ACTIVE', id
FROM departments WHERE code = 'QA';

INSERT IGNORE INTO employees (first_name, last_name, email, phone, job_title, salary, hire_date, status, department_id)
SELECT 'Meera', 'Iyer', 'meera.iyer@apisentinel.local', '+919876543213', 'SDET Lead', 1450000.00, '2022-11-20', 'ACTIVE', id
FROM departments WHERE code = 'QA';

INSERT IGNORE INTO employees (first_name, last_name, email, phone, job_title, salary, hire_date, status, department_id)
SELECT 'Karthik', 'Reddy', 'karthik.reddy@apisentinel.local', '+919876543214', 'HR Business Partner', 700000.00, '2024-01-08', 'ON_LEAVE', id
FROM departments WHERE code = 'HR';

INSERT IGNORE INTO employees (first_name, last_name, email, phone, job_title, salary, hire_date, status, department_id)
SELECT 'Ananya', 'Desai', 'ananya.desai@apisentinel.local', '+919876543215', 'Financial Analyst', 880000.00, '2023-09-05', 'INACTIVE', id
FROM departments WHERE code = 'FIN';
