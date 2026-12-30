package com.apisentinel.automation.tests.employee;

import com.apisentinel.automation.base.BaseRestTest;
import com.apisentinel.automation.models.EmployeePayload;
import com.apisentinel.automation.utils.DataFactory;
import com.apisentinel.automation.utils.ResponseAssertions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Epic("REST API Automation")
@Feature("Employee CRUD, Search & Pagination")
public class EmployeeCrudTests extends BaseRestTest {

    @Test(description = "End-to-end employee lifecycle: Create -> Get -> Update -> Delete -> Verify 404")
    @Severity(SeverityLevel.BLOCKER)
    public void fullEmployeeCrudLifecycle() {
        Long deptId = firstDepartmentId();
        Long newDeptId = secondDepartmentId();
        EmployeePayload createPayload = DataFactory.validEmployee(deptId);

        Response createRes = employeeClient.create(adminToken(), createPayload);
        Assert.assertEquals(createRes.getStatusCode(), 201);
        ResponseAssertions.assertResponseTimeWithinThreshold(createRes);
        Long id = createRes.jsonPath().getLong("id");
        Assert.assertNotNull(id);
        Assert.assertEquals(createRes.jsonPath().getString("email"), createPayload.email().toLowerCase());

        try {
            Response getRes = employeeClient.getById(adminToken(), id);
            Assert.assertEquals(getRes.getStatusCode(), 200);
            Assert.assertEquals(getRes.jsonPath().getString("firstName"), createPayload.firstName());

            EmployeePayload updatePayload = new EmployeePayload(
                    "Updated",
                    createPayload.lastName(),
                    createPayload.email(),
                    createPayload.phone(),
                    "Lead SDET",
                    new BigDecimal("1125000.00"),
                    createPayload.hireDate(),
                    "ON_LEAVE",
                    newDeptId
            );
            Response updateRes = employeeClient.update(adminToken(), id, updatePayload);
            Assert.assertEquals(updateRes.getStatusCode(), 200);
            Assert.assertEquals(updateRes.jsonPath().getString("firstName"), "Updated");
            Assert.assertEquals(updateRes.jsonPath().getString("jobTitle"), "Lead SDET");
            Assert.assertEquals(updateRes.jsonPath().getString("status"), "ON_LEAVE");
            Assert.assertEquals(updateRes.jsonPath().getLong("departmentId"), newDeptId.longValue());

            Response deleteRes = employeeClient.delete(adminToken(), id);
            Assert.assertEquals(deleteRes.getStatusCode(), 204);

            Response afterDelete = employeeClient.getById(adminToken(), id);
            Assert.assertEquals(afterDelete.getStatusCode(), 404);
        } finally {
            employeeClient.delete(adminToken(), id);
        }
    }

    @Test(description = "Pagination and sorting return accurate metadata and order")
    public void listEmployeesWithPaginationAndSorting() {
        Response res = employeeClient.list(userToken(), Map.of(
                "page", 0,
                "size", 2,
                "sortBy", "salary",
                "sortDir", "desc"
        ));

        Assert.assertEquals(res.getStatusCode(), 200);
        Assert.assertEquals(res.jsonPath().getInt("page"), 0);
        Assert.assertEquals(res.jsonPath().getInt("size"), 2);
        Assert.assertTrue(res.jsonPath().getLong("totalElements") >= 6);
        List<Double> salaries = res.jsonPath().getList("content.salary", Double.class);
        Assert.assertEquals(salaries.size(), 2);
        Assert.assertTrue(salaries.get(0) >= salaries.get(1),
                "Expected salaries sorted descending");
    }

    @Test(description = "Filter employees by status and department")
    public void filterEmployeesByDepartmentAndStatus() {
        Long deptId = firstDepartmentId();
        Response res = employeeClient.list(adminToken(), Map.of(
                "departmentId", deptId,
                "status", "ACTIVE"
        ));

        Assert.assertEquals(res.getStatusCode(), 200);
        List<String> statuses = res.jsonPath().getList("content.status", String.class);
        Assert.assertFalse(statuses.isEmpty());
        for (String status : statuses) {
            Assert.assertEquals(status, "ACTIVE");
        }
    }

    @Test(description = "Search employees by keyword matches email or name")
    public void searchEmployeesByKeyword() {
        Response res = employeeClient.list(adminToken(), Map.of("search", "aarav"));

        Assert.assertEquals(res.getStatusCode(), 200);
        Assert.assertTrue(res.jsonPath().getLong("totalElements") >= 1);
        Assert.assertTrue(res.jsonPath().getString("content[0].email").toLowerCase().contains("aarav"));
    }
}
