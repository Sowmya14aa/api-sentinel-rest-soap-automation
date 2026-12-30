# Test Summary Report — API Sentinel

## 1. Local Execution Summary (H2 MySQL-Mode Demo Profile)

- **Target Service:** `app/` Spring Boot 3.4.2 (`--spring.profiles.active=h2 --server.port=18080`)
- **Framework:** `automation/` REST Assured 5.5.0 + TestNG 7.10.2 + Allure 2.29.1 (`allure-report` 2.27.0)
- **Execution Time (TestNG suite):** ~9.1 seconds (warmed session token)

### Unit Tests (`app/`)
| Test Class | Passed | Failed |
| --- | :---: | :---: |
| `JwtServiceTest` | 3 | 0 |
| `DepartmentServiceTest` | 3 | 0 |
| `EmployeeServiceTest` | 4 | 0 |
| **Total (`app/`)** | **10** | **0** |

### Independent Automation Suite (`automation/`)
| Suite / Class | Total | Passed | Failed | Skipped |
| --- | :---: | :---: | :---: | :---: |
| `AuthTests` | 5 | 5 | 0 | 0 |
| `SecurityTests` | 7 | 7 | 0 | 0 |
| `DepartmentTests` | 5 | 5 | 0 | 0 |
| `EmployeeCrudTests` | 4 | 4 | 0 | 0 |
| `NegativeTests` | 11 | 11 | 0 | 0 |
| `BoundaryTests` | 8 | 8 | 0 | 0 |
| `JsonContractTests` | 5 | 5 | 0 | 0 |
| `SoapEmployeeTests` | 11 | 11 | 0 | 0 |
| `DatabaseReconciliationTests` | 4 | 0 | 0 | 4 (local `DB_ENABLED=false`) |
| **Total (`automation/`)** | **60** | **56** | **0** | **4** |

> **Full MySQL 8 CI Execution (Verified):** GitHub Actions run [`52709036666`](https://github.com/Sowmya14aa/api-sentinel-rest-soap-automation/actions/runs/52709036666) passed end-to-end against `mysql:8.0`:
> - `app/` unit tests: **10 run, 0 failed, 0 errors, 0 skipped**
> - `database/validation_queries.sql` (15 queries): **Passed**
> - `automation/` full suite (including `DatabaseReconciliationTests`): **60 run, 0 failed, 0 errors, 0 skipped** (`10.36 s`)
> - Allure HTML report deployed to GitHub Pages: https://sowmya14aa.github.io/api-sentinel-rest-soap-automation/ (`HTTP 200 OK`)

## 2. Live SOAP Verification Sample
`POST /ws` (`getEmployeeDetails` for `employeeId=1`) returned `HTTP 200 OK` with XSD-valid XML:
```xml
<SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
  <SOAP-ENV:Header/>
  <SOAP-ENV:Body>
    <getEmployeeDetailsResponse xmlns="http://apisentinel.com/ws/employees">
      <employee>
        <id>1</id><firstName>Aarav</firstName><lastName>Sharma</lastName>
        <email>aarav.sharma@apisentinel.local</email><status>ACTIVE</status>
        <departmentId>1</departmentId><departmentName>Engineering</departmentName>
      </employee>
    </getEmployeeDetailsResponse>
  </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```
`GET /ws/employees.wsdl` returned `HTTP 200 OK` with all 4 WSDL operations.

## 3. Defects Found & Resolved
4 real issues were discovered and fixed during testing (`BUG-001` through `BUG-004`). See [BUG_REPORTS.md](BUG_REPORTS.md) for root causes and fixes.

## 4. Known Limitations
- Local verification used the `h2` MySQL-mode profile because Docker/MySQL credentials were not configured locally; full MySQL 8 JDBC verification is executed by GitHub Actions CI.
- SOAP endpoints intentionally omit WS-Security headers to keep the demo focused on WSDL/XSD/Fault validation.
- **Live Cloud Demo (Render Free Tier, `h2` profile):** Verified `HTTP 200 OK` on `/actuator/health`, `/swagger-ui.html`, `/ws/employees.wsdl`, and live `POST /ws` (`getEmployeeDetails`) at `https://api-sentinel-service.onrender.com`. Free tier spins down on idle (~50s cold start) and resets H2 data on container restart.
