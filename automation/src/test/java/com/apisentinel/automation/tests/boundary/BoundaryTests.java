package com.apisentinel.automation.tests.boundary;

import com.apisentinel.automation.base.BaseRestTest;
import com.apisentinel.automation.models.EmployeePayload;
import com.apisentinel.automation.utils.DataFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

@Epic("REST API Automation")
@Feature("Boundary Value Analysis")
public class BoundaryTests extends BaseRestTest {

    @DataProvider(name = "invalidSalaries")
    public Object[][] invalidSalaries() {
        return new Object[][]{
                {"zero", BigDecimal.ZERO},
                {"negative", new BigDecimal("-100.00")},
                {"above_max", new BigDecimal("10000000.01")}
        };
    }

    @Test(dataProvider = "invalidSalaries", description = "Out-of-range salary values return 400")
    public void invalidSalaryReturns400(String label, BigDecimal salary) {
        EmployeePayload payload = new EmployeePayload(
                "Salary", "Boundary", "sal." + label + "." + DataFactory.uniqueTag() + "@apisentinel.local",
                "+919876500010", "QA Engineer", salary, LocalDate.now().minusDays(5).toString(),
                "ACTIVE", firstDepartmentId()
        );
        Response res = employeeClient.create(adminToken(), payload);
        Assert.assertEquals(res.getStatusCode(), 400, "Failed for salary case: " + label);
    }

    @Test(description = "Minimum valid salary (0.01) and 2-char name are accepted and cleaned up")
    public void minimumValidBoundaryValuesSucceed() {
        EmployeePayload payload = new EmployeePayload(
                "Ab", "Cd", "min." + DataFactory.uniqueTag() + "@apisentinel.local",
                "9876543210", "QA", new BigDecimal("0.01"), LocalDate.now().toString(),
                "ACTIVE", firstDepartmentId()
        );
        Response res = employeeClient.create(adminToken(), payload);
        Assert.assertEquals(res.getStatusCode(), 201);
        Long id = res.jsonPath().getLong("id");
        try {
            Assert.assertNotNull(id);
        } finally {
            employeeClient.delete(adminToken(), id);
        }
    }

    @Test(description = "Blank firstName and lastName return 400")
    public void blankMandatoryFieldsReturn400() {
        EmployeePayload payload = new EmployeePayload(
                "   ", "", "blank." + DataFactory.uniqueTag() + "@apisentinel.local",
                "+919876543210", "QA Engineer", new BigDecimal("500000.00"),
                LocalDate.now().minusDays(2).toString(), "ACTIVE", firstDepartmentId()
        );
        Response res = employeeClient.create(adminToken(), payload);
        Assert.assertEquals(res.getStatusCode(), 400);
        Assert.assertTrue(res.jsonPath().getList("violations").size() >= 2);
    }

    @Test(description = "First name exceeding 50 characters returns 400")
    public void firstNameAboveMaxLengthReturns400() {
        String longName = "A".repeat(51);
        EmployeePayload payload = new EmployeePayload(
                longName, "Valid", "long." + DataFactory.uniqueTag() + "@apisentinel.local",
                "+919876543210", "QA Engineer", new BigDecimal("500000.00"),
                LocalDate.now().minusDays(2).toString(), "ACTIVE", firstDepartmentId()
        );
        Response res = employeeClient.create(adminToken(), payload);
        Assert.assertEquals(res.getStatusCode(), 400);
    }

    @Test(description = "Phone format shorter than 10 digits or with letters returns 400")
    public void invalidPhoneFormatsReturn400() {
        EmployeePayload shortPhone = new EmployeePayload(
                "Phone", "Short", "ph1." + DataFactory.uniqueTag() + "@apisentinel.local",
                "12345", "QA Engineer", new BigDecimal("500000.00"),
                LocalDate.now().minusDays(2).toString(), "ACTIVE", firstDepartmentId()
        );
        Assert.assertEquals(employeeClient.create(adminToken(), shortPhone).getStatusCode(), 400);

        EmployeePayload alphaPhone = new EmployeePayload(
                "Phone", "Alpha", "ph2." + DataFactory.uniqueTag() + "@apisentinel.local",
                "98765ABCDE", "QA Engineer", new BigDecimal("500000.00"),
                LocalDate.now().minusDays(2).toString(), "ACTIVE", firstDepartmentId()
        );
        Assert.assertEquals(employeeClient.create(adminToken(), alphaPhone).getStatusCode(), 400);
    }

    @Test(description = "Pagination size above 100 or negative page index returns 400")
    public void invalidPaginationBoundariesReturn400() {
        Assert.assertEquals(employeeClient.list(adminToken(), java.util.Map.of("size", 101)).getStatusCode(), 400);
        Assert.assertEquals(employeeClient.list(adminToken(), java.util.Map.of("size", 0)).getStatusCode(), 400);
        Assert.assertEquals(employeeClient.list(adminToken(), java.util.Map.of("page", -1)).getStatusCode(), 400);
    }
}
