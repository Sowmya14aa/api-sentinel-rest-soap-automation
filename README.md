# API Sentinel — REST & SOAP API Automation & Contract Testing Framework

[![API Sentinel CI/CD](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/workflows/ci.yml/badge.svg)](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/workflows/ci.yml)

**API Sentinel** is a complete, portfolio-grade **Java API Automation & Contract Testing** project built to test **both a REST API and a genuine Spring-WS SOAP web service** backed by **MySQL 8**.

It uses **two completely independent Maven modules**:
1. **`app/`** — A Spring Boot 3.4 target backend exposing JWT-secured REST endpoints (`/api/**`) with Swagger/OpenAPI 3.1 **and** a real WSDL/XSD-validated SOAP service (`/ws/**`).
2. **`automation/`** — A black-box Java QA automation framework with **zero compile-time dependency** on `app/`. It validates REST, SOAP, JSON/XML contracts, security/RBAC, boundaries, negative paths, and MySQL 8 database state strictly over the network (`HTTP`, `SOAP/XML`, `JDBC`).

Designed specifically to be **clean, real, and easy for a 2026 CS fresher to explain in QA / SDET / Automation Engineer interviews**.

---

## Live Links & Deployment Status

| Resource | Link / Status |
| --- | --- |
| **GitHub Repository** | [github.com/Sowmya14aa/api-sentinel-rest-soap-automation](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation) |
| **Live Allure Test Report (GitHub Pages)** | [sowmya14aa.github.io/api-sentinel-rest-soap-automation](https://sowmya14aa.github.io/api-sentinel-rest-soap-automation/) |
| **Latest Verified CI/CD Run (MySQL 8)** | [GitHub Actions Run #52709036666](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/runs/52709036666) — `10/10` unit + `60/60` automated tests passing |
| **Render Live API Deployment (Swagger + WSDL)** | **Ready to deploy** via included [render.yaml](render.yaml) *(no fake URL listed — add your live Render URL here after authorizing Render in your account; see [Deploy to Render](#deploy-to-render-free-tier) below)* |
| **Local Swagger UI** *(when running `app/`)* | `http://localhost:8080/swagger-ui.html` |
| **Local SOAP WSDL** *(when running `app/`)* | `http://localhost:8080/ws/employees.wsdl` |

---

## Problems This Project Solves

Most fresher API testing repos only hit a public dummy site (like ReqRes) with 4–5 happy-path GET calls. That leaves gaps interviewers immediately notice. **API Sentinel solves those real QA engineering challenges:**

1. **No genuine SOAP practice:** Many enterprise teams (banking, healthcare, insurance, ERP) still maintain SOAP services alongside REST. Instead of faking SOAP with JSON, API Sentinel runs **Spring-WS** with a real auto-generated **WSDL 1.1**, **XSD request/response validation**, XPath assertions, and structured **SOAP Fault** checks.
2. **Tightly coupled tests:** Putting tests inside the backend repo blurs unit testing and black-box QA. Here, `automation/` has **zero Maven dependency** on `app/` — it runs against local, Docker, CI, or cloud URLs (like Render) using environment overrides.
3. **Happy-path-only coverage:** Production defects hide in boundaries, malformed inputs, duplicate conflicts, auth bypasses, and stale contracts. API Sentinel systematically automates **CRUD, BVA, negative handling, RBAC security, SQLi safety, security headers, Draft-04 JSON Schema contracts, and XSD XML contracts**.
4. **Skipping database verification:** A `200 OK` JSON response doesn't prove data persisted accurately. `DatabaseReconciliationTests` connects to **MySQL 8 via JDBC** to reconcile API creates/updates/deletes row-by-row and enforce FK, duplicate, and NULL checks — paired with **15 standalone SQL validation queries**.
5. **Hard-to-debug CI failures:** Without UI screenshots, API failures can be cryptic. `AllureFailureListener` acts as the API equivalent of a failure screenshot by automatically attaching the **redacted request and full response** to Allure reports whenever a test fails.
6. **Flaky retry hacks:** Zero retry wrappers are used. Tests create unique UUID-tagged data via `DataFactory` and clean up created records in `finally` blocks.

---

## What the Project Includes

### 1. Target Backend Service (`app/`)
- **Authentication & RBAC:** `POST /api/auth/login` (BCrypt + signed HS256 JWT), `GET /api/auth/me`, seeded `ADMIN` and `USER` demo accounts with env-configurable passwords.
- **Departments REST API:** Create (`ADMIN`), Get by ID, List all (with live employee count), Get employees by department.
- **Employees REST API:** Full CRUD (`ADMIN` writes, `ADMIN`/`USER` reads), pagination, sorting (`sortBy` allowlist), filtering (`departmentId`, `status`), and parameterized keyword search.
- **Strict Validation & Error Contract:** Mandatory fields, email & phone regex, min/max lengths, salary range (`0.01` to `10,000,000.00`), past-or-present ISO dates, duplicate email/code (`409`), missing IDs (`404`), malformed JSON (`400`), unsupported HTTP method (`405`), unsupported media type (`415`), standardized `ApiError` JSON (no stack-trace leaks), plus security response headers (`X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, `Cache-Control`, `Permissions-Policy`).
- **Genuine SOAP Web Service (`/ws`, WSDL at `/ws/employees.wsdl`):**
  1. `getEmployeeDetails`
  2. `verifyEmployee`
  3. `getDepartmentDetails`
  4. `getEmployeesByDepartment`
  - Enforces request and response XML schema validation via `PayloadValidatingInterceptor` and returns structured `SOAP-ENV:Fault` responses with `<detail>` (`errorCode`, `errorMessage`).
- **Unit Tests:** 10 JUnit 5 + Mockito unit tests covering JWT generation/expiry and service rules.
- **Observability:** `/actuator/health` readiness endpoint for Docker, CI, and Render.

### 2. Independent Automation Framework (`automation/`)
- **9 Focused Test Suites (60 automated tests):**
  - `AuthTests` (5) — ADMIN/USER login, `/me`, wrong password, unknown email
  - `SecurityTests` (7) — missing/invalid/expired JWT (`401`), `USER` forbidden (`403`), SQL injection safety, security headers
  - `DepartmentTests` (5) — list seeded, create & retrieve, duplicate code (`409`), department employees, `404`
  - `EmployeeCrudTests` (4) — full E2E lifecycle (`201 → 200 → 200 → 204 → 404`), pagination & descending sort, department/status filter, keyword search
  - `NegativeTests` (11) — duplicate email (`409`), unknown ID (`404`), invalid email/date, future date, malformed JSON, `405`, `415`, non-numeric path ID, invalid `sortBy`
  - `BoundaryTests` (8) — salary `0`/`-100`/`10000000.01`/`0.01` (`@DataProvider`), blank fields, max name length (`51`), short/alpha phone, pagination limits
  - `JsonContractTests` (5) — JSON Schema validation for login, user profile, department, paged employees, and `ApiError`
  - `SoapEmployeeTests` (11) — WSDL contract, all 4 operations with XPath + XSD checks, unknown employee verify, missing element fault, negative ID fault, `RESOURCE_NOT_FOUND` fault, wrong namespace, malformed XML
  - `DatabaseReconciliationTests` (4) — JDBC verification of API Create/Update/Delete, FK orphan check, duplicate email check, NULL check
- **Reusable Design:** `TestConfig` (env/sys-prop overrides), `BaseRestTest` (cached JWT login + `@BeforeSuite` warmup), `BaseSoapTest`, `BaseDbTest`, modular API clients, Jackson records, `XmlValidationUtil`, `DbHelper`, `DataFactory`, and `AllureFailureListener`.

### 3. Database, Postman, Docker, CI/CD & Docs
- **`database/`:** MySQL 8 `schema.sql`, `seed.sql`, and **`validation_queries.sql`** (15 queries covering `INNER JOIN`, `LEFT JOIN` orphans, empty departments, `GROUP BY`, `HAVING`, `COUNT`, duplicates, NULLs, salary analytics, invalid email/date/salary audits, RBAC counts).
- **`postman/`:** Ready-to-import `API_Sentinel.postman_collection.json` (Auth, Departments, Employees, Negative cases, SOAP XML + Fault requests) and `API_Sentinel.postman_environment.json`.
- **Docker:** Multi-stage `app/Dockerfile` (`eclipse-temurin:21`) + `docker-compose.yml` (`mysql:8.0` + `app` with healthchecks).
- **Render Blueprint:** `render.yaml` for free-tier Docker deployment of `app/` (`h2` profile).
- **GitHub Actions (`.github/workflows/ci.yml`):** Builds `app/` + unit tests → starts `mysql:8.0` service + `app/` → runs 15 SQL queries → runs all 60 REST/SOAP/Contract/Security/JDBC tests → generates Allure HTML report → uploads artifacts & publishes Allure to GitHub Pages.
- **8 Portfolio Docs:** Architecture, API/SOAP Spec, Test Plan & RTM, 38 Manual Test Cases, Real Bug Reports, Test Summary Report, Interview Prep (2-min pitch, 3 resume bullets, 15 Q&As), and this README.

---

## Architecture Overview

```mermaid
flowchart LR
    subgraph QA["automation/ (Independent Java Maven QA Framework)"]
        T["TestNG Suites (60 tests)"]
        C["Clients (Auth, Dept, Employee, SOAP)"]
        V["Validators (JSON Schema, XSD/XPath, JDBC)"]
        A["Allure Reporter (Failure Req/Res Attachments)"]
        T --> C --> V --> A
    end

    subgraph APP["app/ (Spring Boot 3.4 Target Service)"]
        SEC["Spring Security (JWT + BCrypt + RBAC + Headers)"]
        REST["REST Controllers (/api/**) + Swagger UI"]
        WS["Spring-WS SOAP (/ws/**) + WSDL + XSD"]
        SVC["Service Layer & Bean Validation"]
        JPA["Spring Data JPA"]
        SEC --> REST --> SVC
        WS --> SVC
        SVC --> JPA
    end

    DB[("MySQL 8 (Default / Docker / CI) or H2 MySQL-Mode (Demo / Render)")]

    C -- "HTTP / JSON + Bearer JWT" --> REST
    C -- "HTTP POST / SOAP 1.1 XML" --> WS
    V -- "JDBC" --> DB
    JPA -- "SQL / Foreign Keys" --> DB
```

---

## Tech Stack

| Layer | Technology & Version | Purpose |
| --- | --- | --- |
| **Language & Build** | Java 17 target (JDK 21 runtime), Maven 3.9 | Cross-platform build & dependency management |
| **Backend (`app/`)** | Spring Boot `3.4.2`, Spring Web, Spring Data JPA | REST API & persistence layer |
| **SOAP Service** | Spring-WS `4.0.11`, `wsdl4j` `1.6.3`, WSDL 1.1 & XSD | Genuine XML/SOAP endpoint with schema validation |
| **Security** | Spring Security, `jjwt` `0.12.6`, BCrypt | Stateless JWT auth, RBAC (`ADMIN`/`USER`), headers |
| **API Docs** | `springdoc-openapi-starter-webmvc-ui` `2.8.4` | Interactive Swagger UI / OpenAPI 3.1 |
| **Databases** | MySQL `8.0` (`mysql-connector-j` `9.1.0`), H2 `2.3.232` | Production-like relational DB + zero-setup demo mode |
| **QA Automation** | REST Assured `5.5.0`, TestNG `7.10.2`, Jackson `2.18.2` | Fluent HTTP/SOAP tests, DataProviders, POJO mapping |
| **Contract Testing** | `json-schema-validator` `5.5.0`, `xml-path` `5.5.0`, `javax.xml.validation` | JSON Schema Draft-04 & XSD validation |
| **Reporting** | Allure TestNG `2.29.1`, `allure-maven` `2.15.2` (CLI `2.27.0`), AspectJ `1.9.22.1` | Interactive HTML reports with failure attachments |
| **DevOps & Tools** | Docker, Docker Compose, GitHub Actions, GitHub Pages, Render Blueprint, Postman | Containerization, CI/CD, live reports & cloud deploy |

---

## Verified Test Results

| Execution Environment | Component | Total | Passed | Failed | Skipped |
| --- | --- | :---: | :---: | :---: | :---: |
| **GitHub Actions CI (`mysql:8.0`)** | `app/` Unit Tests (JUnit 5 + Mockito) | 10 | 10 | 0 | 0 |
| **GitHub Actions CI (`mysql:8.0`)** | `automation/` Full Suite (REST, Auth, Security, Contract, Boundary, Negative, SOAP & JDBC) | 60 | 60 | 0 | 0 |
| **Local Demo (`h2` profile)** | `automation/` Suite (`DB_ENABLED=false`) | 60 | 56 | 0 | 4 |

- **CI Run Proof:** [GitHub Actions Run #52709036666](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/runs/52709036666) (green end-to-end, including 15 SQL integrity queries + Allure Pages deploy).

### Real Bugs Caught & Fixed During Development
All 4 defects documented in [docs/BUG_REPORTS.md](docs/BUG_REPORTS.md) were real issues caught during execution:
- **BUG-001:** JSON Schema `exclusiveMinimum` syntax mismatch with REST Assured's `fge` Draft-04 validator.
- **BUG-002:** Groovy `Number.class` conversion threw `NumberFormatException` on decimal salary strings.
- **BUG-003:** `SOAP_BASE_URL` / `API_BASE_URL` overrides did not dynamically update `TestConfig.soapWsdlUrl()`.
- **BUG-004:** `allure-maven` failed resolving `allure-commandline:zip:2.29.1` from Maven Central (pinned verified `2.27.0`).

---

## Screenshot

### Swagger UI (OpenAPI 3.1)
![API Sentinel Swagger UI](docs/screenshots/swagger-ui.png)

---

## How to Run Locally

### Option 1: Zero-Setup Demo (H2 MySQL-Mode Profile)
```bash
# Terminal 1 — Start REST + SOAP service
cd app
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Terminal 2 — Run automation suite (skip JDBC against external MySQL)
cd automation
mvn clean test -DDB_ENABLED=false

# Generate Allure HTML report
mvn allure:report
```
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- SOAP WSDL: `http://localhost:8080/ws/employees.wsdl`
- Health Check: `http://localhost:8080/actuator/health`

### Option 2: Full Stack with Docker Compose (MySQL 8)
```bash
cp .env.example .env
# Edit .env with your own passwords & JWT secret
docker compose up --build -d

# Wait until healthy, then run ALL 60 tests including JDBC reconciliation
cd automation
mvn clean test
```

### Postman Import
Import both files from `postman/` into Postman:
1. `API_Sentinel.postman_collection.json`
2. `API_Sentinel.postman_environment.json`

Run **1. Auth → Login as ADMIN** first to populate `{{adminToken}}` automatically.

---

## Deploy to Render (Free Tier)

This repository ships with a ready-to-use **[render.yaml](render.yaml)** blueprint so you can host the live Swagger UI and SOAP WSDL endpoint publicly on Render (zero paid database required — uses the `h2` MySQL-mode demo profile and auto-binds Render's `$PORT`).

1. Sign in to [Render](https://render.com) and click **New → Blueprint**.
2. Connect this GitHub repository: `Sowmya14aa/api-sentinel-rest-soap-automation`.
3. Render automatically detects `render.yaml` (`api-sentinel-service`, Docker, `rootDir: app`, health check `/actuator/health`).
4. Enter values for the prompted secrets (`DEMO_ADMIN_PASSWORD` and `DEMO_USER_PASSWORD`); `JWT_SECRET` is auto-generated by Render.
5. Click **Apply** and wait for the Docker build & health check to turn **Live**.
6. Verify your live endpoints:
   - `https://<your-service>.onrender.com/actuator/health` → `{"status":"UP"}`
   - `https://<your-service>.onrender.com/swagger-ui.html` → Interactive Swagger UI
   - `https://<your-service>.onrender.com/ws/employees.wsdl` → Genuine SOAP WSDL 1.1
7. **Run the automation framework directly against your live Render URL:**
   ```bash
   cd automation
   mvn clean test \
     -DAPI_BASE_URL=https://<your-service>.onrender.com \
     -DDEMO_ADMIN_PASSWORD=<your-admin-password> \
     -DDEMO_USER_PASSWORD=<your-user-password> \
     -DDB_ENABLED=false
   ```
8. Once live, replace the Render row in the **Live Links** table at the top of this README with your actual Render URL!

> **Note on Render Free Tier:** Free services spin down after inactivity, so the very first request after idle time may take ~30–60 seconds to wake up. Also remember H2 resets on container restart (use a managed MySQL instance if you need persistent cloud data).

---

## Project Structure

```text
api-sentinel-rest-soap-automation/
├── app/                         # Spring Boot 3.4 REST + genuine Spring-WS SOAP service
│   ├── Dockerfile               # Multi-stage JDK/JRE 21 image
│   └── src/                     # Controllers, SOAP endpoint, XSD, Security, JPA, unit tests
├── automation/                  # Independent Maven QA framework (zero dep on app/)
│   └── src/test/
│       ├── java/.../            # config, base, clients, models, utils, listeners, 9 test suites
│       └── resources/           # schemas (JSON), xml (templates + XSD), testdata, testng.xml
├── database/                    # schema.sql, seed.sql, 15 validation_queries.sql
├── postman/                     # Exported Postman collection & environment JSON
├── docs/                        # 7 concise QA docs + screenshots/
├── docker-compose.yml           # MySQL 8 + app with healthchecks
├── render.yaml                  # 1-click Render Blueprint deployment config
├── .env.example                 # Safe environment variable template (no secrets)
└── .github/workflows/ci.yml     # MySQL 8 CI + SQL checks + Allure Pages deploy
```

---

## Documentation Index

1. [Architecture & ER Diagram](docs/ARCHITECTURE.md)
2. [REST API & SOAP WSDL Specification](docs/API_AND_SOAP_SPEC.md)
3. [Test Plan, RTM & Contract Update Guide](docs/TEST_PLAN_AND_RTM.md)
4. [Manual Test Cases (38 Cases)](docs/TEST_CASES.md)
5. [Real Bug Reports & Fixes](docs/BUG_REPORTS.md)
6. [Test Summary Report](docs/TEST_SUMMARY_REPORT.md)
7. [Interview Prep (2-Min Pitch, Resume Bullets & 15 Q&As)](docs/INTERVIEW_PREP.md)
