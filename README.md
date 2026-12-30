# API Sentinel

[![API Sentinel CI/CD](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/workflows/ci.yml/badge.svg)](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/workflows/ci.yml)

Java API automation and contract testing project covering a **REST API** and a **Spring-WS SOAP service** backed by **MySQL 8**.

The repository has two independent Maven modules:
- **`app/`** — Spring Boot 3.4 backend exposing JWT-secured REST endpoints (`/api/**`) with Swagger UI and a SOAP service (`/ws/**`) with WSDL 1.1 and XSD validation.
- **`automation/`** — Standalone Maven test suite with zero compile dependency on `app/`. It tests REST, SOAP, JSON/XML contracts, RBAC security, boundary values, and MySQL 8 state over HTTP, XML, and JDBC.

---

## Live Links

| Resource | URL |
| --- | --- |
| **GitHub Repository** | https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation |
| **Allure Report (GitHub Pages)** | https://sowmya14aa.github.io/api-sentinel-rest-soap-automation/ |
| **Swagger UI (Render)** | https://api-sentinel-service.onrender.com/swagger-ui.html |
| **SOAP WSDL (Render)** | https://api-sentinel-service.onrender.com/ws/employees.wsdl |
| **Health Check (Render)** | https://api-sentinel-service.onrender.com/actuator/health |
| **Latest CI Run (MySQL 8)** | [Actions Run #52711263728](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/runs/52711263728) |

*Note: Render's free tier spins down when idle, so the first request after inactivity takes ~50 seconds. The hosted instance uses the `h2` MySQL-mode profile and resets on restart.*

---

## What It Solves

- **Tests both REST and SOAP in one codebase:** Many backend systems still expose SOAP alongside REST. Instead of mocking XML responses, `app/` runs Spring-WS with an auto-generated WSDL, XSD request/response validation, and SOAP Faults.
- **Black-box separation:** `automation/` has no Maven dependency on `app/`, so the exact same suite runs against localhost, Docker Compose, GitHub Actions, or Render using system properties or environment variables.
- **Beyond happy-path CRUD:** Covers negative inputs, boundary values, auth/RBAC checks, SQL-injection-safe queries, security headers, JSON Schema validation, XSD validation, and SOAP Fault handling.
- **Database verification:** Uses JDBC against MySQL 8 to confirm API creates, updates, and deletes match stored rows and to check FK integrity, duplicate emails, and NULLs.
- **Actionable failure logs:** `AllureFailureListener` attaches the latest redacted HTTP/SOAP request and full response to Allure reports whenever a test fails. No retry wrappers are used; tests generate unique data and clean up created records.

---

## Features

### Target Service (`app/`)
- **Auth & RBAC:** `POST /api/auth/login` (BCrypt + HS256 JWT), `GET /api/auth/me`, seeded `ADMIN` and `USER` accounts via env-configurable passwords.
- **Departments:** Create (`ADMIN`), get by ID, list all with employee counts, get employees by department.
- **Employees:** Create/update/delete (`ADMIN`), get/list (`ADMIN`, `USER`) with pagination, allowlisted sorting, department/status filters, and parameterized search.
- **Validation & Errors:** Bean Validation rules, duplicate checks (`409`), missing IDs (`404`), malformed JSON (`400`), unsupported method (`405`), unsupported media type (`415`), standardized `ApiError` JSON, and security headers (`X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, `Cache-Control`, `Permissions-Policy`).
- **SOAP (`/ws`, `/ws/employees.wsdl`):** `getEmployeeDetails`, `verifyEmployee`, `getDepartmentDetails`, and `getEmployeesByDepartment` with `PayloadValidatingInterceptor` and structured `SOAP-ENV:Fault` details.
- **Unit Tests:** 10 JUnit 5 + Mockito tests covering JWT logic and service rules.

### Automation Framework (`automation/`)
60 TestNG tests across 9 classes:
- `AuthTests` (5) — ADMIN/USER login, `/me`, wrong password, unknown email
- `SecurityTests` (7) — missing/invalid/expired JWT (`401`), `USER` forbidden (`403`), SQLi payload safety, security headers
- `DepartmentTests` (5) — list seeded, create/get, duplicate code (`409`), employees by dept, `404`
- `EmployeeCrudTests` (4) — create → get → update → delete → `404`, pagination/sort, filter, search
- `NegativeTests` (11) — duplicate email (`409`), `404`, invalid email/date, future date, malformed JSON, `405`, `415`, non-numeric ID, invalid `sortBy`
- `BoundaryTests` (8) — salary boundaries via `@DataProvider`, blank fields, name length, phone regex, pagination limits
- `JsonContractTests` (5) — Draft-04 JSON Schema checks for login, `/me`, department, paged employees, and `ApiError`
- `SoapEmployeeTests` (11) — WSDL contract, 4 operations with XPath + XSD validation, missing element fault, negative ID fault, `RESOURCE_NOT_FOUND` fault, wrong namespace, malformed XML
- `DatabaseReconciliationTests` (4) — JDBC verification of API CRUD, orphan FK check, duplicate email check, mandatory column NULL check

### Supporting Assets
- `database/` — `schema.sql`, `seed.sql`, and `validation_queries.sql` (15 queries using `INNER JOIN`, `LEFT JOIN`, `GROUP BY`, `HAVING`, `COUNT`, duplicate/NULL/salary/date audits).
- `postman/` — `API_Sentinel.postman_collection.json` and `API_Sentinel.postman_environment.json`.
- `docker-compose.yml` + `app/Dockerfile` — MySQL 8 + app containers with health checks.
- `render.yaml` — Render blueprint for the hosted demo service.
- `.github/workflows/ci.yml` — builds `app/`, runs unit tests, starts `mysql:8.0` and `app/`, runs the 15 SQL queries, executes all 60 automated tests, generates the Allure report, uploads artifacts, and deploys Allure to GitHub Pages.

---

## Architecture

```mermaid
flowchart LR
    subgraph QA["automation/ (Standalone Maven QA Suite)"]
        T["TestNG Suites (60 tests)"]
        C["Clients (Auth, Dept, Employee, SOAP)"]
        V["Validators (JSON Schema, XSD/XPath, JDBC)"]
        A["Allure Listener (Req/Res on Failure)"]
        T --> C --> V --> A
    end

    subgraph APP["app/ (Spring Boot 3.4 Service)"]
        SEC["Spring Security (JWT + BCrypt + RBAC + Headers)"]
        REST["REST Controllers (/api/**) + Swagger UI"]
        WS["Spring-WS SOAP (/ws/**) + WSDL + XSD"]
        SVC["Service Layer & Validation"]
        JPA["Spring Data JPA"]
        SEC --> REST --> SVC
        WS --> SVC
        SVC --> JPA
    end

    DB[("MySQL 8 (Docker / CI) or H2 MySQL-Mode (Local / Render)")]

    C -- "HTTP / JSON + Bearer JWT" --> REST
    C -- "HTTP POST / SOAP XML" --> WS
    V -- "JDBC" --> DB
    JPA -- "SQL / Foreign Keys" --> DB
```

---

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Language & Build** | Java 17 target (JDK 21), Maven 3.9 |
| **Backend** | Spring Boot `3.4.2`, Spring Web, Spring Data JPA, Bean Validation |
| **SOAP** | Spring-WS `4.0.11`, `wsdl4j` `1.6.3`, WSDL 1.1, XSD |
| **Security & Docs** | Spring Security, `jjwt` `0.12.6`, BCrypt, `springdoc-openapi-starter-webmvc-ui` `2.8.4` |
| **Database** | MySQL `8.0` (`mysql-connector-j` `9.1.0`), H2 `2.3.232` |
| **Automation** | REST Assured `5.5.0`, TestNG `7.10.2`, Jackson `2.18.2`, `json-schema-validator` `5.5.0`, `xml-path` `5.5.0` |
| **Reporting & Ops** | Allure TestNG `2.29.1`, `allure-maven` `2.15.2` (CLI `2.27.0`), AspectJ `1.9.22.1`, Docker, Docker Compose, GitHub Actions, GitHub Pages, Render, Postman |

---

## Test Results

| Environment | Suite | Total | Passed | Failed | Skipped |
| --- | --- | :---: | :---: | :---: | :---: |
| **GitHub Actions (`mysql:8.0`)** | `app/` Unit Tests (JUnit 5 + Mockito) | 10 | 10 | 0 | 0 |
| **GitHub Actions (`mysql:8.0`)** | `automation/` Full Suite (REST, SOAP, Contract, Security, JDBC) | 60 | 60 | 0 | 0 |
| **Local (`h2` profile)** | `automation/` Suite (`DB_ENABLED=false`) | 60 | 56 | 0 | 4 |

### Bugs Found & Fixed
Four real defects were caught during test execution and logged in [docs/BUG_REPORTS.md](docs/BUG_REPORTS.md):
- **BUG-001:** JSON Schema `exclusiveMinimum` syntax mismatch with `fge` Draft-04 validation.
- **BUG-002:** Groovy `Number.class` conversion threw `NumberFormatException` on decimal salary strings.
- **BUG-003:** `SOAP_BASE_URL` / `API_BASE_URL` overrides did not update `TestConfig.soapWsdlUrl()`.
- **BUG-004:** `allure-maven` could not resolve `allure-commandline:zip:2.29.1` from Maven Central (pinned `2.27.0`).

---

## Swagger UI Screenshot

![API Sentinel Swagger UI](docs/screenshots/swagger-ui.png)

---

## Running Locally

### H2 Profile (no MySQL required)
```bash
# Terminal 1 — start target service
cd app
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Terminal 2 — run automation suite and build Allure report
cd automation
mvn clean test -DDB_ENABLED=false
mvn allure:report
```

### Docker Compose (MySQL 8)
```bash
cp .env.example .env
# Edit .env with your own passwords and JWT secret
docker compose up --build -d

cd automation
mvn clean test
```

### Running Against the Hosted Render API
```bash
cd automation
mvn clean test \
  -DAPI_BASE_URL=https://api-sentinel-service.onrender.com \
  -DDEMO_ADMIN_PASSWORD=<admin-password> \
  -DDEMO_USER_PASSWORD=<user-password> \
  -DDB_ENABLED=false
```

### Postman
Import `postman/API_Sentinel.postman_collection.json` and `postman/API_Sentinel.postman_environment.json`. Run **1. Auth → Login as ADMIN** first to set `{{adminToken}}`.

---

## Repository Layout

```text
api-sentinel-rest-soap-automation/
├── app/                         # Spring Boot 3.4 REST + Spring-WS SOAP service
├── automation/                  # Standalone Maven QA framework (zero dep on app/)
├── database/                    # schema.sql, seed.sql, 15 validation_queries.sql
├── postman/                     # Postman collection and environment exports
├── docs/                        # Architecture, spec, test plan, cases, bugs, summary
├── docker-compose.yml           # MySQL 8 + app with health checks
├── render.yaml                  # Render blueprint config
├── .env.example                 # Environment variable template
└── .github/workflows/ci.yml     # MySQL 8 CI + SQL checks + Allure Pages deploy
```

---

## Documentation

1. [Architecture & ER Diagram](docs/ARCHITECTURE.md)
2. [REST API & SOAP Specification](docs/API_AND_SOAP_SPEC.md)
3. [Test Plan, RTM & Contract Guide](docs/TEST_PLAN_AND_RTM.md)
4. [Manual Test Cases (38 Cases)](docs/TEST_CASES.md)
5. [Bug Reports](docs/BUG_REPORTS.md)
6. [Test Summary Report](docs/TEST_SUMMARY_REPORT.md)
7. [Interview Prep Notes](docs/INTERVIEW_PREP.md)
