# Manual Test Cases — API Sentinel (38 Cases)

Status values reflect **actual verified execution** (`PASS` = executed and passed against live app; `CI-VERIFIED` = updated after GitHub Actions MySQL 8 run).

## Authentication & Profile (TC-01 to TC-05)
| ID | Scenario | Expected Result | Status |
| --- | --- | --- | --- |
| TC-01 | Login with valid `ADMIN` credentials | `200 OK`, Bearer JWT, `user.role = ADMIN` | PASS |
| TC-02 | Login with valid `USER` credentials | `200 OK`, Bearer JWT, `user.role = USER` | PASS |
| TC-03 | Call `GET /api/auth/me` with valid JWT | `200 OK`, matching email & role | PASS |
| TC-04 | Login with wrong password | `401 Unauthorized`, standardized `ApiError`, no stack trace | PASS |
| TC-05 | Login with unknown email | `401 Unauthorized`, no user enumeration | PASS |

## Departments (TC-06 to TC-10)
| ID | Scenario | Expected Result | Status |
| --- | --- | --- | --- |
| TC-06 | List all seeded departments | `200 OK`, at least 4 departments | PASS |
| TC-07 | Create and retrieve new department (`ADMIN`) | `201 Created`, then `200 OK` with `employeeCount = 0` | PASS |
| TC-08 | Create department with duplicate code `ENG` | `409 Conflict` | PASS |
| TC-09 | Get employees by department ID (`USER`) | `200 OK`, non-empty employee array | PASS |
| TC-10 | Get non-existent department ID `999999` | `404 Not Found` | PASS |

## Employees CRUD, Search & Pagination (TC-11 to TC-14)
| ID | Scenario | Expected Result | Status |
| --- | --- | --- | --- |
| TC-11 | Full lifecycle: Create → Get → Update → Delete → Get | `201` → `200` → `200` → `204` → `404` | PASS |
| TC-12 | List with `page=0&size=2&sortBy=salary&sortDir=desc` | `200 OK`, descending salary order & page metadata | PASS |
| TC-13 | Filter by `departmentId` and `status=ACTIVE` | `200 OK`, all items have `status = ACTIVE` | PASS |
| TC-14 | Search employees by keyword `aarav` | `200 OK`, matching employee returned | PASS |

## Negative & Boundary Value Analysis (TC-15 to TC-24)
| ID | Scenario | Expected Result | Status |
| --- | --- | --- | --- |
| TC-15 | Create employee with duplicate email | `409 Conflict` | PASS |
| TC-16 | Get/Delete non-existent employee ID `999999` | `404 Not Found` | PASS |
| TC-17 | Invalid email format | `400 Bad Request` with field violation | PASS |
| TC-18 | Invalid date format `2025-13-45` | `400 Bad Request`, no stack trace | PASS |
| TC-19 | Future `hireDate` | `400 Bad Request` | PASS |
| TC-20 | Malformed JSON body `{invalid-json` | `400 Bad Request`, no stack trace | PASS |
| TC-21 | Unsupported HTTP method (`PATCH`) & `Content-Type: text/plain` | `405` / `415` | PASS |
| TC-22 | Non-numeric path ID `/api/employees/abc` & invalid `sortBy` | `400 Bad Request` | PASS |
| TC-23 | Salary boundary: `0`, `-100`, `10000000.01`, and valid `0.01` | `400` for invalid; `201` for `0.01` | PASS |
| TC-24 | Blank/max name length, short/alpha phone, `size=0/101`, `page=-1` | `400 Bad Request` | PASS |

## Security & Contracts (TC-25 to TC-29)
| ID | Scenario | Expected Result | Status |
| --- | --- | --- | --- |
| TC-25 | Missing, malformed, or expired JWT | `401 Unauthorized`, no stack trace | PASS |
| TC-26 | `USER` role attempts `POST/PUT/DELETE` employees or `POST` dept | `403 Forbidden` | PASS |
| TC-27 | SQLi-style search payload `' OR '1'='1' --` | `200 OK`, `totalElements = 0`, no SQL leak | PASS |
| TC-28 | Security response headers (`nosniff`, `DENY`, `no-referrer`, `no-store`) | All headers present | PASS |
| TC-29 | JSON Schema validation (`login`, `me`, `department`, `paged`, `ApiError`) | All 5 schemas pass Draft-04 validation | PASS |

## SOAP & XML (TC-30 to TC-34)
| ID | Scenario | Expected Result | Status |
| --- | --- | --- | --- |
| TC-30 | `GET /ws/employees.wsdl` availability | `200 OK`, defines all 4 operations | PASS |
| TC-31 | `getEmployeeDetails` & `getDepartmentDetails` valid requests | `200 OK`, XSD-valid XML & accurate values | PASS |
| TC-32 | `verifyEmployee` active vs unknown email | `exists=true/active=true` vs `false/false` | PASS |
| TC-33 | `getEmployeesByDepartment` valid request | `200 OK`, matching `totalCount`, XSD-valid | PASS |
| TC-34 | SOAP Faults: missing element, negative ID, unknown ID, wrong NS, malformed XML | Proper SOAP Fault / error response, no stack trace | PASS |

## Database Reconciliation — MySQL 8 (TC-35 to TC-38)
| ID | Scenario | Expected Result | Status |
| --- | --- | --- | --- |
| TC-35 | Reconcile API Create/Update/Delete directly in MySQL via JDBC | Exact DB row match, then deleted | SKIPPED (local H2 mode; runs on CI MySQL 8) |
| TC-36 | Foreign-key orphan check (`LEFT JOIN ... WHERE d.id IS NULL`) | `0` orphan rows | SKIPPED (local H2 mode; runs on CI MySQL 8) |
| TC-37 | Duplicate email check (`GROUP BY LOWER(email) HAVING COUNT(*) > 1`) | `0` duplicate groups | SKIPPED (local H2 mode; runs on CI MySQL 8) |
| TC-38 | NULL check on mandatory employee columns | `0` rows with NULL | SKIPPED (local H2 mode; runs on CI MySQL 8) |
