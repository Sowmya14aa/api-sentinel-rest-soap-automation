# Architecture — API Sentinel

## 1. High-Level System Architecture

API Sentinel follows a **strict two-component design** so the QA automation framework has **zero compile-time dependency** on the Spring Boot target service. All verification happens over HTTP/JSON, SOAP/XML, and JDBC — mirroring real-world enterprise QA teams.

```mermaid
flowchart LR
    subgraph QA["automation/ (Independent Java Maven QA Framework)"]
        T["TestNG Suites (REST, SOAP, Contract, Security, DB)"]
        C["Clients (Auth, Dept, Employee, SOAP)"]
        V["Validators (JSON Schema, XSD/XPath, JDBC)"]
        A["Allure Reporter (Failure Req/Res Attachments)"]
        T --> C --> V --> A
    end

    subgraph APP["app/ (Spring Boot 3.4 Target Service)"]
        SEC["Spring Security (JWT + BCrypt + RBAC + Headers)"]
        REST["REST Controllers (/api/**) + OpenAPI 3 Swagger"]
        WS["Spring-WS SOAP Endpoint (/ws/**) + WSDL + XSD"]
        SVC["Service Layer (Validation & Business Rules)"]
        JPA["Spring Data JPA"]
        SEC --> REST --> SVC
        WS --> SVC
        SVC --> JPA
    end

    DB[("MySQL 8 (Default / CI) or H2 MySQL-Mode (Demo)")]

    C -- "HTTP / JSON + Bearer JWT" --> REST
    C -- "HTTP POST / SOAP XML" --> WS
    V -- "JDBC Queries" --> DB
    JPA -- "SQL / Foreign Keys" --> DB
```

## 2. REST vs SOAP Layer Comparison

| Aspect | REST API (`/api/**`) | SOAP Service (`/ws/**`) |
| --- | --- | --- |
| Framework | Spring Web MVC + `springdoc-openapi` | Spring-WS (`MessageDispatcherServlet`) |
| Contract | OpenAPI 3 (`/v3/api-docs`, `/swagger-ui.html`) + JSON Schemas | Auto-generated WSDL 1.1 (`/ws/employees.wsdl`) + `employees.xsd` |
| Payload Format | JSON | SOAP 1.1 XML Envelope |
| Validation | Jakarta Bean Validation (`@Valid`) + `GlobalExceptionHandler` | `PayloadValidatingInterceptor` (request & response XSD validation) |
| Error Contract | Standardized `ApiError` JSON (`400/401/403/404/405/409/415`) | Structured `SOAP-ENV:Fault` with `<detail>` (`errorCode`, `errorMessage`) |
| Auth | Stateless JWT Bearer token (`ADMIN` / `USER` RBAC) | Open demo SOAP endpoint for XML/WSDL testing |

## 3. Database Entity-Relationship Diagram

```mermaid
erDiagram
    DEPARTMENTS ||--o{ EMPLOYEES : "has"
    USER_ACCOUNTS {
        bigint id PK
        varchar email UK "NOT NULL"
        varchar full_name "NOT NULL"
        varchar password_hash "BCrypt, NOT NULL"
        enum role "ADMIN | USER"
        boolean active "DEFAULT true"
        timestamp created_at
    }
    DEPARTMENTS {
        bigint id PK
        varchar code UK "2-20 chars, uppercase"
        varchar name UK "2-100 chars"
        varchar location "nullable"
        timestamp created_at
    }
    EMPLOYEES {
        bigint id PK
        varchar first_name "2-50 chars, NOT NULL"
        varchar last_name "2-50 chars, NOT NULL"
        varchar email UK "NOT NULL"
        varchar phone "10-15 digits, optional +"
        varchar job_title "2-80 chars, NOT NULL"
        decimal salary "CHECK > 0"
        date hire_date "past or present"
        enum status "ACTIVE | ON_LEAVE | INACTIVE"
        bigint department_id FK "REFERENCES departments(id)"
        timestamp created_at
        timestamp updated_at
    }
```

## 4. Automation Framework Package Layout

| Package | Responsibility |
| --- | --- |
| `config/` | `TestConfig` (env vars → system properties → `config.properties`) |
| `base/` | `BaseRestTest` (cached JWT login), `BaseSoapTest`, `BaseDbTest` |
| `clients/` | Reusable HTTP/SOAP wrappers (`AuthClient`, `DepartmentClient`, `EmployeeClient`, `SoapClient`) |
| `models/` | Jackson request/response Java records |
| `utils/` | `DataFactory`, `ResponseAssertions`, `XmlValidationUtil`, `DbHelper` |
| `listeners/` | `AllureFailureListener` (attaches redacted request & response on failure) |
| `tests/` | 9 focused suites: `auth`, `department`, `employee`, `negative`, `boundary`, `security`, `contract`, `soap`, `db` |
