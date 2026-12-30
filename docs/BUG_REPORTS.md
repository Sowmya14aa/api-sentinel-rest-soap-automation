# Bug Reports — API Sentinel

## Bug Report Template

| Field | Description |
| --- | --- |
| **Bug ID** | `BUG-XXX` |
| **Title** | Concise summary of the defect |
| **Severity / Priority** | Critical / High / Medium / Low |
| **Component** | `app/` REST / SOAP / DB / `automation/` |
| **Steps to Reproduce** | Minimal reproducible steps |
| **Expected Result** | Expected behavior |
| **Actual Result** | Observed behavior / error |
| **Root Cause & Fix** | Why it occurred and how it was resolved |
| **Status** | Open / Fixed & Verified |

---

## Real Defects Found & Fixed During Development

### BUG-001: JSON Schema `exclusiveMinimum` syntax mismatch in `employee.schema.json`
- **Severity / Priority:** Medium / High
- **Component:** `automation/src/test/resources/schemas/employee.schema.json`
- **Found By:** `JsonContractTests.pagedEmployeesResponseMatchesSchema`
- **Expected Result:** `GET /api/employees` JSON payload passes schema contract validation.
- **Actual Result:** `InvalidSchemaException: value has incorrect type (found integer, expected one of [boolean])` for keyword `exclusiveMinimum`.
- **Root Cause & Fix:** REST Assured's `json-schema-validator` uses `fge/json-schema-validator` (Draft-04 rules), where `exclusiveMinimum` must be a boolean alongside `minimum`. Updated `salary` rule to `"minimum": 0, "exclusiveMinimum": true` and aligned all 6 schema `$schema` declarations to `draft-04/schema#`.
- **Status:** Fixed & Verified

### BUG-002: Groovy `Number.class` conversion threw `NumberFormatException` on decimal salary
- **Severity / Priority:** Low / Medium
- **Component:** `automation/src/test/java/com/apisentinel/automation/tests/employee/EmployeeCrudTests.java`
- **Found By:** `EmployeeCrudTests.listEmployeesWithPaginationAndSorting`
- **Expected Result:** Salaries extracted from paginated response and asserted in descending order.
- **Actual Result:** `java.lang.NumberFormatException: For input string: "1450000.0"` inside `JsonPath.getList("content.salary", Number.class)`.
- **Root Cause & Fix:** REST Assured's Groovy `ObjectConverter` attempted integer parsing when typed to abstract `Number.class`. Changed extraction to `Double.class`.
- **Status:** Fixed & Verified

### BUG-003: `SOAP_BASE_URL` override did not update derived `soapWsdlUrl()`
- **Severity / Priority:** High / High
- **Component:** `automation/src/test/java/com/apisentinel/automation/config/TestConfig.java`
- **Found By:** `SoapEmployeeTests.wsdlIsAvailableAndExposesAllOperations` (run against non-default port `18080`)
- **Expected Result:** Overriding `-DAPI_BASE_URL=http://localhost:18080` or `-DSOAP_BASE_URL` routes WSDL fetches to that host/port.
- **Actual Result:** `java.net.ConnectException: Connection refused` because `config.properties` pinned `soap.wsdl.url=http://localhost:8080/ws/employees.wsdl`, taking precedence over the overridden base URL.
- **Root Cause & Fix:** Updated `TestConfig.soapBaseUrl()` and `TestConfig.soapWsdlUrl()` to check explicit JVM/env overrides first and derive dependent URLs automatically.
- **Status:** Fixed & Verified

### BUG-004: `allure-maven` failed to resolve `allure-commandline:zip:2.29.1` from Maven Central
- **Severity / Priority:** Medium / High
- **Component:** `automation/pom.xml`
- **Found By:** `mvn allure:report`
- **Expected Result:** `mvn allure:report` downloads Allure CLI and builds HTML report in `target/allure-report`.
- **Actual Result:** `DependencyResolutionException: Could not find artifact io.qameta.allure:allure-commandline:zip:2.29.1 in central`.
- **Root Cause & Fix:** Allure 2.29.1 CLI zip is not published on Maven Central; `2.27.0` is published and verified (`HTTP 200`). Pinned `allure-maven` `<reportVersion>` to `2.27.0` while keeping `allure-testng` at `2.29.1`.
- **Status:** Fixed & Verified
