package com.apisentinel.automation.tests.department;

import com.apisentinel.automation.base.BaseRestTest;
import com.apisentinel.automation.models.DepartmentPayload;
import com.apisentinel.automation.utils.DataFactory;
import com.apisentinel.automation.utils.ResponseAssertions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("REST API Automation")
@Feature("Department Management")
public class DepartmentTests extends BaseRestTest {

    @Test(description = "List all seeded departments")
    public void listDepartmentsReturnsSeededRecords() {
        Response res = departmentClient.listAll(adminToken());

        Assert.assertEquals(res.getStatusCode(), 200);
        ResponseAssertions.assertResponseTimeWithinThreshold(res);
        Assert.assertTrue(res.jsonPath().getList("$").size() >= 4, "Expected at least 4 seeded departments");
    }

    @Test(description = "Create and retrieve a new department as ADMIN")
    public void createAndGetDepartment() {
        DepartmentPayload payload = DataFactory.validDepartment();
        Response createRes = departmentClient.create(adminToken(), payload);

        Assert.assertEquals(createRes.getStatusCode(), 201);
        Long id = createRes.jsonPath().getLong("id");
        Assert.assertNotNull(id);
        Assert.assertEquals(createRes.jsonPath().getString("code"), payload.code());

        Response getRes = departmentClient.getById(adminToken(), id);
        Assert.assertEquals(getRes.getStatusCode(), 200);
        Assert.assertEquals(getRes.jsonPath().getString("name"), payload.name());
        Assert.assertEquals(getRes.jsonPath().getInt("employeeCount"), 0);
    }

    @Test(description = "Duplicate department code returns 409 Conflict")
    public void createDuplicateDepartmentCodeReturns409() {
        DepartmentPayload duplicate = new DepartmentPayload("ENG", "Engineering Duplicate", "Delhi");
        Response res = departmentClient.create(adminToken(), duplicate);

        Assert.assertEquals(res.getStatusCode(), 409);
        Assert.assertEquals(res.jsonPath().getInt("status"), 409);
    }

    @Test(description = "Get employees belonging to Engineering department")
    public void getEmployeesByDepartment() {
        Long deptId = firstDepartmentId();
        Response res = departmentClient.getEmployees(userToken(), deptId);

        Assert.assertEquals(res.getStatusCode(), 200);
        Assert.assertTrue(res.jsonPath().getList("$").size() >= 1, "Expected employees in first department");
    }

    @Test(description = "Get non-existent department returns 404")
    public void getNonExistentDepartmentReturns404() {
        Response res = departmentClient.getById(adminToken(), 999999L);

        Assert.assertEquals(res.getStatusCode(), 404);
        Assert.assertEquals(res.jsonPath().getInt("status"), 404);
    }
}
