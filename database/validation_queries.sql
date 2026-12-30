-- =============================================================================
-- API Sentinel — 15 Database Validation Queries (MySQL 8)
-- Used for QA reconciliation, data integrity audits, and interview demos.
-- =============================================================================

-- 1. INNER JOIN: Verify every employee resolves to a valid department
SELECT e.id, e.first_name, e.last_name, e.email, d.code AS dept_code, d.name AS dept_name
FROM employees e
INNER JOIN departments d ON e.department_id = d.id
ORDER BY e.id;

-- 2. LEFT JOIN (Orphan Check): Detect employees with missing department FK (expected: 0 rows)
SELECT e.id, e.email, e.department_id
FROM employees e
LEFT JOIN departments d ON e.department_id = d.id
WHERE d.id IS NULL;

-- 3. LEFT JOIN (Empty Departments): Identify departments with zero employees
SELECT d.id, d.code, d.name, COUNT(e.id) AS employee_count
FROM departments d
LEFT JOIN employees e ON d.id = e.department_id
GROUP BY d.id, d.code, d.name
ORDER BY employee_count ASC, d.code ASC;

-- 4. GROUP BY + COUNT: Employee headcount per department
SELECT d.code, d.name, COUNT(e.id) AS total_employees
FROM departments d
LEFT JOIN employees e ON d.id = e.department_id
GROUP BY d.id, d.code, d.name
ORDER BY total_employees DESC;

-- 5. GROUP BY + HAVING: Departments with more than 1 employee
SELECT d.code, d.name, COUNT(e.id) AS total_employees
FROM departments d
INNER JOIN employees e ON d.id = e.department_id
GROUP BY d.id, d.code, d.name
HAVING COUNT(e.id) > 1
ORDER BY total_employees DESC;

-- 6. Duplicate Email Check (case-insensitive, expected: 0 rows)
SELECT LOWER(email) AS normalized_email, COUNT(*) AS occurrence_count
FROM employees
GROUP BY LOWER(email)
HAVING COUNT(*) > 1;

-- 7. Duplicate Department Code Check (expected: 0 rows)
SELECT UPPER(code) AS dept_code, COUNT(*) AS occurrence_count
FROM departments
GROUP BY UPPER(code)
HAVING COUNT(*) > 1;

-- 8. NULL Check on Mandatory Employee Columns (expected: 0 rows)
SELECT id, email
FROM employees
WHERE first_name IS NULL
   OR last_name IS NULL
   OR email IS NULL
   OR phone IS NULL
   OR job_title IS NULL
   OR salary IS NULL
   OR hire_date IS NULL
   OR status IS NULL
   OR department_id IS NULL;

-- 9. Invalid Salary Check (zero or negative salary, expected: 0 rows)
SELECT id, email, salary
FROM employees
WHERE salary <= 0;

-- 10. Status Distribution Check: Count employees by employment status
SELECT status, COUNT(*) AS status_count
FROM employees
GROUP BY status
ORDER BY status_count DESC;

-- 11. Salary Analytics by Department: MIN, MAX, AVG salary per department
SELECT d.code, d.name,
       MIN(e.salary) AS min_salary,
       MAX(e.salary) AS max_salary,
       ROUND(AVG(e.salary), 2) AS avg_salary
FROM departments d
INNER JOIN employees e ON d.id = e.department_id
GROUP BY d.id, d.code, d.name
ORDER BY avg_salary DESC;

-- 12. Future Hire Date Integrity Check (expected: 0 rows)
SELECT id, email, hire_date
FROM employees
WHERE hire_date > CURDATE();

-- 13. Invalid Email Format Audit (expected: 0 rows)
SELECT id, email
FROM employees
WHERE email NOT LIKE '%_@_%._%';

-- 14. RBAC User Account Audit: Count accounts per role and active flag
SELECT role, active, COUNT(*) AS account_count
FROM user_accounts
GROUP BY role, active
ORDER BY role, active DESC;

-- 15. Recently Updated Employees (reconciliation check after PUT operations)
SELECT e.id, e.email, e.status, e.salary, d.code AS dept_code, e.created_at, e.updated_at
FROM employees e
INNER JOIN departments d ON e.department_id = d.id
ORDER BY e.updated_at DESC
LIMIT 10;
