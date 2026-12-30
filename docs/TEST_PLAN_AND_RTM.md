# Test Plan & Requirements Traceability Matrix (RTM)

## 1. Test Strategy
API Sentinel applies a **layered API quality strategy**:
1. **Unit Tests (`app/`)** — JUnit 5 + Mockito verify JWT generation/expiry and department/employee business rules without booting a server.
2. **Functional REST Tests (`automation/`)** — CRUD lifecycles, filtering, sorting, pagination, search, and response-time SLA checks.
3. **Negative & Boundary Value Analysis** — Mandatory fields, min/max lengths, zero/negative/above-max salary, phone regex, invalid/future dates, malformed JSON, HTTP 405/415, duplicate records (409), missing IDs (404).
4. **Security & RBAC Tests** — Missing/invalid/expired JWT (401), `USER` vs `ADMIN` role enforcement (403), SQL-injection-style payload parameterization, no stack-trace leaks, and security response headers.
5. **Contract Testing** — JSON Schema Draft-04 validation for REST payloads/errors and live XSD validation for SOAP XML responses.
6. **Database Reconciliation** — JDBC checks against MySQL 8 verifying API Create/Update/Delete persistence, FK integrity, uniqueness, and zero NULLs.

**Flaky-test policy:** Zero retry wrappers. Tests generate unique test data via `DataFactory` and clean up created records in `finally` blocks.

## 2. Requirements Traceability Matrix (RTM)

| Req ID | Requirement | Automated Test Class | Type |
| --- | --- | --- | --- |
| REQ-01 | JWT login (`ADMIN`, `USER`) & `/me` profile | `AuthTests` | REST / Auth |
| REQ-02 | Invalid credentials return `401` without leaks | `AuthTests` | Negative / Auth |
| REQ-03 | Department create, read, list, duplicate (`409`), dept employees | `DepartmentTests` | REST Functional |
| REQ-04 | Employee full CRUD lifecycle (`201` → `200` → `200` → `204` → `404`) | `EmployeeCrudTests` | REST E2E |
| REQ-05 | Pagination, sorting, status/department filter, search | `EmployeeCrudTests` | REST Functional |
| REQ-06 | Duplicate email (`409`), `404`, bad date, malformed JSON, `405`, `415` | `NegativeTests` | Negative |
| REQ-07 | Salary, name length, phone regex, pagination boundaries | `BoundaryTests` | Boundary (BVA) |
| REQ-08 | Missing/invalid/expired JWT (`401`), RBAC (`403`), SQLi, headers | `SecurityTests` | Security |
| REQ-09 | JSON Schema conformance for success & `ApiError` responses | `JsonContractTests` | Contract |
| REQ-10 | WSDL contract, 4 SOAP ops, XPath, XSD & Fault handling | `SoapEmployeeTests` | SOAP / XML |
| REQ-11 | API-to-DB persistence, FK integrity, duplicate & NULL checks | `DatabaseReconciliationTests` | Database (JDBC) |

## 3. How to Update Contracts (JSON Schema & XSD)
- **REST JSON Schema change:**
  1. Update the Spring Boot DTO in `app/src/main/java/com/apisentinel/app/dto/`.
  2. Update the matching schema in `automation/src/test/resources/schemas/*.schema.json`.
  3. Re-run `mvn test` inside `automation/` — `JsonContractTests` will immediately flag any mismatch.
- **SOAP XSD change:**
  1. Update `app/src/main/resources/xsd/employees.xsd` and `EmployeeSoapEndpoint.java`.
  2. Mirror the updated XSD into `automation/src/test/resources/xml/employees.xsd` (kept separate to preserve zero compile dependency).
  3. Re-run `SoapEmployeeTests` to verify both server-side `PayloadValidatingInterceptor` and client-side `XmlValidationUtil` pass.
