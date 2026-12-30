package com.apisentinel.automation.tests.negative;

import com.apisentinel.automation.base.BaseRestTest;
import com.apisentinel.automation.models.EmployeePayload;
import com.apisentinel.automation.utils.DataFactory;
import com.apisentinel.automation.utils.ResponseAssertions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Epic("REST API Automation")
@Feature("Negative & Error Handling")
public class NegativeTests extends BaseRestTest {

    @Test(description = "Creating employee with duplicate email returns 409 Conflict")
    public void duplicateEmailReturns409() {
        Long deptId = firstDepartmentId();
        EmployeePayload payload = DataFactory.validEmployeeWithEmail(deptId, "aarav.sharma@apisentinel.local");

        Response res = employeeClient.create(adminToken(), payload);
        Assert.assertEquals(res.getStatusCode(), 409);
        Assert.assertEquals(res.jsonPath().getInt("status"), 409);
    }

    @Test(description = "Get non-existent employee ID returns 404")
    public void getNonExistentEmployeeReturns404() {
        Response res = employeeClient.getById(adminToken(), 999999L);

        Assert.assertEquals(res.getStatusCode(), 404);
        Assert.assertEquals(res.jsonPath().getInt("status"), 404);
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Delete non-existent employee returns 404")
    public void deleteNonExistentEmployeeReturns404() {
        Response res = employeeClient.delete(adminToken(), 999999L);
        Assert.assertEquals(res.getStatusCode(), 404);
    }

    @Test(description = "Invalid email format returns 400 with field violation")
    public void invalidEmailFormatReturns400() {
        EmployeePayload payload = DataFactory.validEmployeeWithEmail(firstDepartmentId(), "not-an-email");
        Response res = employeeClient.create(adminToken(), payload);

        Assert.assertEquals(res.getStatusCode(), 400);
        Assert.assertFalse(res.jsonPath().getList("violations").isEmpty());
    }

    @Test(description = "Invalid hireDate format returns 400")
    public void invalidHireDateFormatReturns400() {
        String badJson = """
                {
                  "firstName": "Date",
                  "lastName": "Tester",
                  "email": "bad.date@apisentinel.local",
                  "phone": "+919876500001",
                  "jobTitle": "QA Engineer",
                  "salary": 500000,
                  "hireDate": "2025-13-45",
                  "departmentId": 1
                }
                """;
        Response res = employeeClient.createRaw(adminToken(), badJson, "application/json");
        Assert.assertEquals(res.getStatusCode(), 400);
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Future hireDate returns 400")
    public void futureHireDateReturns400() {
        EmployeePayload payload = new EmployeePayload(
                "Future", "Hire", "future." + DataFactory.uniqueTag() + "@apisentinel.local",
                "+919876500002", "QA Engineer", new BigDecimal("500000.00"),
                LocalDate.now().plusDays(10).toString(), "ACTIVE", firstDepartmentId()
        );
        Response res = employeeClient.create(adminToken(), payload);
        Assert.assertEquals(res.getStatusCode(), 400);
    }

    @Test(description = "Malformed JSON body returns 400")
    public void malformedJsonReturns400() {
        Response res = employeeClient.createRaw(adminToken(), "{invalid-json", "application/json");

        Assert.assertEquals(res.getStatusCode(), 400);
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Unsupported HTTP method PATCH returns 405")
    public void unsupportedMethodReturns405() {
        Response res = employeeClient.patchUnsupported(adminToken(), 1);
        Assert.assertEquals(res.getStatusCode(), 405);
    }

    @Test(description = "Unsupported Content-Type text/plain returns 415")
    public void unsupportedContentTypeReturns415() {
        Response res = employeeClient.createRaw(adminToken(), "firstName=John", "text/plain");
        Assert.assertEquals(res.getStatusCode(), 415);
    }

    @Test(description = "Non-numeric employee ID in path returns 400")
    public void nonNumericEmployeeIdReturns400() {
        Response res = employeeClient.getById(adminToken(), "abc");
        Assert.assertEquals(res.getStatusCode(), 400);
    }

    @Test(description = "Invalid sortBy field returns 400")
    public void invalidSortFieldReturns400() {
        Response res = employeeClient.list(adminToken(), Map.of("sortBy", "nonExistentColumn"));
        Assert.assertEquals(res.getStatusCode(), 400);
    }
}
