package com.apisentinel.automation.tests.contract;

import com.apisentinel.automation.base.BaseRestTest;
import com.apisentinel.automation.config.TestConfig;
import com.apisentinel.automation.models.LoginRequest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

@Epic("Contract Testing")
@Feature("JSON Schema Validation")
public class JsonContractTests extends BaseRestTest {

    @Test(description = "POST /api/auth/login matches login-response.schema.json")
    public void loginResponseMatchesSchema() {
        Response res = authClient.login(new LoginRequest(TestConfig.adminEmail(), TestConfig.adminPassword()));
        Assert.assertEquals(res.getStatusCode(), 200);
        res.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/login-response.schema.json"));
    }

    @Test(description = "GET /api/auth/me matches user-profile.schema.json")
    public void userProfileMatchesSchema() {
        Response res = authClient.me(adminToken());
        Assert.assertEquals(res.getStatusCode(), 200);
        res.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/user-profile.schema.json"));
    }

    @Test(description = "GET /api/departments/{id} matches department.schema.json")
    public void departmentResponseMatchesSchema() {
        Long deptId = firstDepartmentId();
        Response res = departmentClient.getById(adminToken(), deptId);
        Assert.assertEquals(res.getStatusCode(), 200);
        res.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/department.schema.json"));
    }

    @Test(description = "GET /api/employees matches paged-employees.schema.json")
    public void pagedEmployeesResponseMatchesSchema() {
        Response res = employeeClient.list(adminToken(), Map.of("page", 0, "size", 5));
        Assert.assertEquals(res.getStatusCode(), 200);
        res.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/paged-employees.schema.json"));
    }

    @Test(description = "404 ApiError response matches api-error.schema.json")
    public void errorResponseMatchesSchema() {
        Response res = employeeClient.getById(adminToken(), 999999L);
        Assert.assertEquals(res.getStatusCode(), 404);
        res.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/api-error.schema.json"));
    }
}
