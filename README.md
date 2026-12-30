# API Sentinel — REST & SOAP API Automation Framework

**API Sentinel** is a clean, interview-ready Java QA Automation project built to test **both a REST API and a genuine Spring-WS SOAP web service** backed by **MySQL 8**.

It uses **two independent Maven modules** so the test framework has **zero compile-time dependency** on the application — it tests over real HTTP/JSON, SOAP/XML, and JDBC just like a production QA team.

- **GitHub Repository:** https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation
- **Live Allure Report (GitHub Pages):** https://sowmya14aa.github.io/api-sentinel-rest-soap-automation/
- **Local Swagger UI (when running `app/`):** `http://localhost:8080/swagger-ui.html`
- **Local SOAP WSDL (when running `app/`):** `http://localhost:8080/ws/employees.wsdl`

---

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Target Service (`app/`)** | Java 17 (JDK 21), Spring Boot 3.4, Spring Web, **Spring-WS (SOAP + WSDL + XSD)**, Spring Data JPA, Spring Security (JWT + BCrypt), Bean Validation, OpenAPI 3 / Swagger UI, MySQL 8 (+ optional `h2` demo profile) |
| **QA Framework (`automation/`)** | Java, REST Assured 5.5, TestNG 7.10, Jackson, JSON Schema Validator, XML/XPath & XSD Validation, JDBC (`mysql-connector-j`), Allure Reports |
| **Tooling & CI/CD** | Postman Collection + Environment, Docker & Docker Compose, GitHub Actions (`mysql:8.0` service + GitHub Pages Allure deploy) |

---

## Project Structure

```text
api-sentinel-rest-soap-automation/
├── app/                   # Spring Boot 3 REST + genuine Spring-WS SOAP service
├── automation/            # Independent Maven QA framework (zero dep on app/)
├── database/              # MySQL 8 schema.sql, seed.sql, 15 validation_queries.sql
├── postman/               # Exported Postman collection & environment JSON
├── docs/                  # Concise QA docs + real screenshots
├── docker-compose.yml     # MySQL 8 + app with healthchecks
└── .github/workflows/ci.yml
```

---

## Verified Test Results

| Execution Environment | Component | Total | Passed | Failed | Skipped |
| --- | --- | :---: | :---: | :---: | :---: |
| **GitHub Actions CI (`mysql:8.0`)** | `app/` Unit Tests (JUnit 5 + Mockito) | 10 | 10 | 0 | 0 |
| **GitHub Actions CI (`mysql:8.0`)** | `automation/` Full Suite (REST, Auth, Security, Contract, Boundary, Negative, SOAP & JDBC) | 60 | 60 | 0 | 0 |
| **Local Demo (`h2` profile)** | `automation/` Suite (`DB_ENABLED=false`) | 60 | 56 | 0 | 4 |

- **CI Run Proof:** [GitHub Actions Run #52709036666](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/runs/52709036666) (green end-to-end, including 15 SQL integrity queries + Allure Pages deploy)

---

## Live Application Screenshot

### Swagger UI (OpenAPI 3.1)
![API Sentinel Swagger UI](docs/screenshots/swagger-ui.png)

---

## Quick Start (Zero Setup with H2 Demo Profile)

### 1. Start the Target App (`app/`)
```bash
cd app
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- SOAP WSDL: `http://localhost:8080/ws/employees.wsdl`

### 2. Run with Docker Compose (MySQL 8)
```bash
cp .env.example .env
docker compose up --build -d
```

### 3. Run the Independent Automation Suite (`automation/`)
```bash
cd automation
# Against H2 demo profile:
mvn clean test -DDB_ENABLED=false

# Against MySQL 8 (Docker Compose or CI):
mvn clean test

# Generate Allure HTML report:
mvn allure:report
```

---

## Documentation Index
1. [Architecture & ER Diagram](docs/ARCHITECTURE.md)
2. [REST API & SOAP WSDL Specification](docs/API_AND_SOAP_SPEC.md)
3. [Test Plan, RTM & Contract Update Guide](docs/TEST_PLAN_AND_RTM.md)
4. [Manual Test Cases (38 Cases)](docs/TEST_CASES.md)
5. [Real Bug Reports & Fixes](docs/BUG_REPORTS.md)
6. [Test Summary Report](docs/TEST_SUMMARY_REPORT.md)
7. [Interview Prep (Pitch, Resume Bullets & 15 Q&As)](docs/INTERVIEW_PREP.md)
