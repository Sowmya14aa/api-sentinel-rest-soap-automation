package com.apisentinel.automation.tests.security;

import com.apisentinel.automation.base.BaseRestTest;
import com.apisentinel.automation.models.EmployeePayload;
import com.apisentinel.automation.utils.DataFactory;
import com.apisentinel.automation.utils.ResponseAssertions;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Epic("REST API Automation")
@Feature("Security & RBAC Controls")
public class SecurityTests extends BaseRestTest {

    @Test(description = "Protected endpoint without JWT returns 401")
    @Severity(SeverityLevel.BLOCKER)
    public void missingJwtReturns401() {
        Response res = employeeClient.list(null, null);
        Assert.assertEquals(res.getStatusCode(), 401);
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Malformed/invalid JWT returns 401")
    public void invalidJwtReturns401() {
        Response res = authClient.me("not.a.valid.jwt.token");
        Assert.assertEquals(res.getStatusCode(), 401);
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Expired JWT returns 401")
    public void expiredJwtReturns401() {
        String fakeSecret = "ApiSentinelDefaultJwtSecretKeyForLocalDevOnlyChangeMe2026!";
        String expired = Jwts.builder()
                .subject("admin@apisentinel.local")
                .claim("role", "ADMIN")
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(fakeSecret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        Response res = authClient.me(expired);
        Assert.assertEquals(res.getStatusCode(), 401);
    }

    @Test(description = "USER role is forbidden (403) from creating, updating, or deleting employees")
    @Severity(SeverityLevel.CRITICAL)
    public void userRoleCannotMutateEmployees() {
        EmployeePayload payload = DataFactory.validEmployee(firstDepartmentId());

        Assert.assertEquals(employeeClient.create(userToken(), payload).getStatusCode(), 403);
        Assert.assertEquals(employeeClient.update(userToken(), 1, payload).getStatusCode(), 403);
        Assert.assertEquals(employeeClient.delete(userToken(), 1).getStatusCode(), 403);
    }

    @Test(description = "USER role is forbidden (403) from creating departments")
    public void userRoleCannotCreateDepartment() {
        Response res = departmentClient.create(userToken(), DataFactory.validDepartment());
        Assert.assertEquals(res.getStatusCode(), 403);
    }

    @Test(description = "SQL-injection-style search payload is parameterized safely and never leaks SQL errors")
    public void sqlInjectionPayloadHandledSafely() {
        Response res = employeeClient.list(adminToken(), Map.of("search", "' OR '1'='1' --"));
        Assert.assertEquals(res.getStatusCode(), 200);
        Assert.assertEquals(res.jsonPath().getLong("totalElements"), 0L);
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Security headers are present on REST responses")
    public void securityHeadersArePresent() {
        Response res = departmentClient.listAll(userToken());
        Assert.assertEquals(res.getStatusCode(), 200);
        ResponseAssertions.assertSecurityHeadersPresent(res);
    }
}
