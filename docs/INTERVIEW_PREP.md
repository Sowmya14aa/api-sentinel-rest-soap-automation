# Interview Preparation Guide — API Sentinel

## 1. Two-Minute Project Pitch
> "I built **API Sentinel**, an independent Java API automation framework that tests both a **REST API** and a **genuine Spring-WS SOAP service** backed by **MySQL 8**. I designed it as two decoupled Maven modules: `app/` is a Spring Boot 3 service exposing JWT-secured REST endpoints documented with OpenAPI 3/Swagger, plus a real WSDL/XSD-validated SOAP service with four XML operations. `automation/` has zero compile dependency on `app/` — it communicates strictly over HTTP/JSON, SOAP/XML, and JDBC, just like a real QA team. It runs REST Assured + TestNG suites across functional CRUD, boundary value analysis, negative error handling, RBAC security, JSON Schema contracts, SOAP XSD/Fault validation, and live database reconciliation, with Allure attaching redacted requests and responses automatically on failure. Everything runs end-to-end in GitHub Actions against a MySQL 8 service container and publishes the live Allure report to GitHub Pages."

## 2. Three Resume Bullet Points
- **Engineered a decoupled Java API & SOAP QA framework** (`REST Assured`, `TestNG`, `Maven`) verifying a Spring Boot 3 service across REST CRUD, JWT/RBAC security, JSON Schema contracts, XSD-validated Spring-WS SOAP operations, and MySQL 8 JDBC reconciliation.
- **Automated negative, boundary, and security checks** including duplicate conflicts (`409`), malformed JSON (`400`), unsupported methods/media types (`405/415`), expired/tampered JWTs (`401`), role restrictions (`403`), SOAP Faults, and SQL-injection-safe parameterized queries.
- **Built a GitHub Actions CI/CD pipeline** spinning up MySQL 8, executing 15 SQL integrity queries and full automated suites, generating Allure HTML reports with failure request/response attachments, and publishing live results to GitHub Pages.

## 3. 15 Likely API / SOAP QA Interview Q&As

1. **Why keep `automation/` completely separate from `app/`?**
   Zero compile dependency proves black-box testing over real network protocols (HTTP/JSON, SOAP/XML, JDBC), mirrors enterprise QA repositories, and allows tests to run against staging/Docker URLs via environment overrides.
2. **What makes your SOAP service "genuine" instead of REST pretending to be SOAP?**
   It uses Spring-WS `MessageDispatcherServlet`, auto-generates a real WSDL 1.1 contract at `/ws/employees.wsdl` from `employees.xsd`, enforces request/response schema validation with `PayloadValidatingInterceptor`, and returns standard `SOAP-ENV:Fault` XML envelopes.
3. **REST vs SOAP — when would you test each differently?**
   REST uses HTTP verbs, status codes (`200/201/204/400/401/403/404/409`), and JSON Schemas. SOAP uses `POST` XML envelopes, namespace/XPath assertions, WSDL contracts, XSD validation, and `<SOAP-ENV:Fault>` elements (often over HTTP `500` or `400`).
4. **How do you handle authentication in REST Assured without logging in before every test?**
   `BaseRestTest` logs in once per role (`ADMIN`, `USER`) using thread-safe lazy initialization and reuses the cached Bearer JWT via reusable client methods.
5. **What is the difference between `401 Unauthorized` and `403 Forbidden`?**
   `401` means unauthenticated (missing, invalid, or expired JWT). `403` means authenticated, but the user's role lacks permission (e.g., `USER` attempting `POST/PUT/DELETE` restricted to `ADMIN`).
6. **How did you attach failure evidence in Allure for API tests?**
   `AllureFailureListener` uses a REST Assured `Filter` and `ThreadLocal` buffers to record the latest request (redacting `Authorization` headers) and response, attaching both to Allure only when a test fails.
7. **Why avoid retry wrappers for flaky tests?**
   Automatic retries mask real race conditions and brittle assertions. Instead, API Sentinel isolates test data with UUID tags (`DataFactory`) and cleans up records inside `finally` blocks.
8. **What is Contract Testing and how did you implement it?**
   It verifies API responses obey an agreed structure (required keys, types, enums, no unexpected fields). I validated REST JSON responses and `ApiError` schemas using Draft-04 JSON Schema Validator, and SOAP XML payloads against `employees.xsd`.
9. **How do you test Boundary Value Analysis (BVA) in APIs?**
   By testing just below, at, and just above limits: salary `0.00`, `-100`, `0.01`, `10000000.01`; names of 1, 2, and 51 characters; phone numbers < 10 digits or alphabetic; pagination `page=-1`, `size=0`, `size=101`.
10. **What SQL checks matter most after API testing?**
    API-to-DB persistence reconciliation (matching salary precision, email normalization, status, FK), orphan FK detection (`LEFT JOIN ... WHERE d.id IS NULL`), duplicate checks (`GROUP BY ... HAVING COUNT(*) > 1`), and NULL checks on mandatory columns.
11. **How do you prevent SQL injection in Spring Boot and test it?**
    Spring Data JPA uses parameterized queries (`:search`), never string concatenation. Our security test sends `' OR '1'='1' --` to the search endpoint and asserts `totalElements == 0` with zero SQL/stack-trace leaks.
12. **How do you configure the framework for different environments (local, Docker, CI)?**
    `TestConfig` resolves keys in priority order: JVM system properties (`-DAPI_BASE_URL=...`) → OS environment variables → `config.properties` defaults.
13. **What is `405 Method Not Allowed` vs `415 Unsupported Media Type`?**
    `405` means the endpoint exists but rejects the HTTP verb (e.g., `PATCH /api/employees/1`). `415` means the request `Content-Type` isn't supported (e.g., sending `text/plain` to a JSON endpoint).
14. **Why include an H2 MySQL-mode profile alongside MySQL 8?**
    MySQL 8 is the default for Docker Compose and GitHub Actions CI, while `spring.profiles.active=h2` enables zero-setup local demos on machines without Docker or a running MySQL server.
15. **What is a real limitation of your current framework that you'd improve next?**
    SOAP operations currently don't use WS-Security headers, and running REST Assured suites sequentially keeps runtime simple; adding WS-Security, parallel TestNG execution with isolated tenant IDs, and k6 load testing are natural next steps.
