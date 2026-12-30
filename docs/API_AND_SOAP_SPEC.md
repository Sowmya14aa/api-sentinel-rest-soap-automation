# REST API & SOAP Specification

Base URL (local / CI): `http://localhost:8080`
- **Swagger UI:** `/swagger-ui.html`
- **OpenAPI JSON:** `/v3/api-docs`
- **WSDL 1.1:** `/ws/employees.wsdl`
- **SOAP Endpoint:** `POST /ws` (`Content-Type: text/xml; charset=utf-8`)
- **SOAP Namespace:** `http://apisentinel.com/ws/employees`

---

## 1. REST Endpoints

| Group | Method | Path | Role | Success | Notes |
| --- | --- | --- | --- | --- | --- |
| Auth | `POST` | `/api/auth/login` | Public | `200 OK` | Returns JWT Bearer token + user profile |
| Auth | `GET` | `/api/auth/me` | Authenticated | `200 OK` | Returns logged-in user profile |
| Departments | `POST` | `/api/departments` | `ADMIN` | `201 Created` | Unique `code` & `name` (`409` on duplicate) |
| Departments | `GET` | `/api/departments/{id}` | `ADMIN`, `USER` | `200 OK` | `404` if not found |
| Departments | `GET` | `/api/departments` | `ADMIN`, `USER` | `200 OK` | Lists all departments + `employeeCount` |
| Departments | `GET` | `/api/departments/{id}/employees` | `ADMIN`, `USER` | `200 OK` | Lists employees in department |
| Employees | `POST` | `/api/employees` | `ADMIN` | `201 Created` | Duplicate email → `409`; validation → `400` |
| Employees | `GET` | `/api/employees/{id}` | `ADMIN`, `USER` | `200 OK` | `404` if not found; non-numeric → `400` |
| Employees | `GET` | `/api/employees` | `ADMIN`, `USER` | `200 OK` | Query params: `page`, `size`, `sortBy`, `sortDir`, `departmentId`, `status`, `search` |
| Employees | `PUT` | `/api/employees/{id}` | `ADMIN` | `200 OK` | Updates fields & department |
| Employees | `DELETE` | `/api/employees/{id}` | `ADMIN` | `204 No Content` | `404` if not found |
| Ops | `GET` | `/actuator/health` | Public | `200 OK` | Used by Docker & CI readiness probes |

### Sample REST Payloads

**`POST /api/auth/login` Response (`200 OK`)**
```json
{
  "token": "<jwt-bearer-token>",
  "tokenType": "Bearer",
  "expiresInMs": 3600000,
  "user": {
    "id": 1,
    "email": "admin@apisentinel.local",
    "fullName": "Sentinel Admin",
    "role": "ADMIN"
  }
}
```

**`POST /api/employees` Request**
```json
{
  "firstName": "Neha",
  "lastName": "Kapoor",
  "email": "neha.kapoor@apisentinel.local",
  "phone": "+919876543299",
  "jobTitle": "QA Automation Engineer",
  "salary": 850000.00,
  "hireDate": "2025-02-01",
  "status": "ACTIVE",
  "departmentId": 1
}
```

**Standardized `ApiError` Response (`400 Bad Request`)**
```json
{
  "timestamp": "2026-12-30T08:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/employees",
  "violations": [
    { "field": "salary", "message": "Salary must be greater than zero" }
  ]
}
```

---

## 2. SOAP Operations (`/ws`, WSDL at `/ws/employees.wsdl`)

| # | Request Element | Key Input | Response Element |
| --- | --- | --- | --- |
| 1 | `getEmployeeDetailsRequest` | `employeeId` (`xs:positiveInteger`) | `getEmployeeDetailsResponse` |
| 2 | `verifyEmployeeRequest` | `email` (`xs:string`) | `verifyEmployeeResponse` (`exists`, `active`, optional profile) |
| 3 | `getDepartmentDetailsRequest` | `departmentId` (`xs:positiveInteger`) | `getDepartmentDetailsResponse` |
| 4 | `getEmployeesByDepartmentRequest` | `departmentId` (`xs:positiveInteger`) | `getEmployeesByDepartmentResponse` (`totalCount` + `employees[]`) |

### Sample SOAP Request (`getEmployeeDetails`)
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:emp="http://apisentinel.com/ws/employees">
  <soapenv:Header/>
  <soapenv:Body>
    <emp:getEmployeeDetailsRequest>
      <emp:employeeId>1</emp:employeeId>
    </emp:getEmployeeDetailsRequest>
  </soapenv:Body>
</soapenv:Envelope>
```

### Sample SOAP Fault (Non-Existent Employee ID)
```xml
<SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
  <SOAP-ENV:Header/>
  <SOAP-ENV:Body>
    <SOAP-ENV:Fault>
      <faultcode>SOAP-ENV:Client</faultcode>
      <faultstring xml:lang="en">Employee not found with id: 999999</faultstring>
      <detail>
        <errorCode>RESOURCE_NOT_FOUND</errorCode>
        <errorMessage>Employee not found with id: 999999</errorMessage>
      </detail>
    </SOAP-ENV:Fault>
  </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```
