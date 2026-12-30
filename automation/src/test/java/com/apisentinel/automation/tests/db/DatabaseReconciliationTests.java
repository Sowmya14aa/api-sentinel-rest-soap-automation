package com.apisentinel.automation.tests.db;

import com.apisentinel.automation.base.BaseDbTest;
import com.apisentinel.automation.models.EmployeePayload;
import com.apisentinel.automation.utils.DataFactory;
import com.apisentinel.automation.utils.DbHelper;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

@Epic("Database Testing")
@Feature("JDBC API-to-DB Reconciliation & Integrity")
public class DatabaseReconciliationTests extends BaseDbTest {

    @Test(description = "Reconcile Employee CREATE, UPDATE, and DELETE between REST API and database")
    @Severity(SeverityLevel.CRITICAL)
    public void employeeApiCrudMatchesDatabaseState() throws SQLException {
        Long deptId = firstDepartmentId();
        EmployeePayload createPayload = DataFactory.validEmployee(deptId);

        Response createRes = employeeClient.create(adminToken(), createPayload);
        Assert.assertEquals(createRes.getStatusCode(), 201);
        long id = createRes.jsonPath().getLong("id");

        try (Connection conn = DbHelper.openConnection()) {
            // Verify CREATE persisted accurately
            Map<String, Object> createdRow = DbHelper.findEmployeeById(conn, id);
            Assert.assertNotNull(createdRow, "Created employee not found in DB");
            Assert.assertEquals(createdRow.get("email"), createPayload.email().toLowerCase());
            Assert.assertEquals(((BigDecimal) createdRow.get("salary")).compareTo(createPayload.salary()), 0);
            Assert.assertEquals(createdRow.get("department_id"), deptId);

            // Update via API and reconcile in DB
            EmployeePayload updatePayload = new EmployeePayload(
                    "DbSynced", createPayload.lastName(), createPayload.email(),
                    createPayload.phone(), "Principal SDET", new BigDecimal("1500000.00"),
                    createPayload.hireDate(), "ON_LEAVE", deptId
            );
            Assert.assertEquals(employeeClient.update(adminToken(), id, updatePayload).getStatusCode(), 200);

            Map<String, Object> updatedRow = DbHelper.findEmployeeById(conn, id);
            Assert.assertNotNull(updatedRow);
            Assert.assertEquals(updatedRow.get("first_name"), "DbSynced");
            Assert.assertEquals(updatedRow.get("job_title"), "Principal SDET");
            Assert.assertEquals(updatedRow.get("status"), "ON_LEAVE");
            Assert.assertEquals(((BigDecimal) updatedRow.get("salary")).compareTo(new BigDecimal("1500000.00")), 0);

            // Delete via API and verify removed from DB
            Assert.assertEquals(employeeClient.delete(adminToken(), id).getStatusCode(), 204);
            Assert.assertNull(DbHelper.findEmployeeById(conn, id), "Deleted employee still exists in DB");
        } finally {
            employeeClient.delete(adminToken(), id);
        }
    }

    @Test(description = "Verify zero orphan employees (FK integrity with departments)")
    public void verifyForeignKeyIntegrity() throws SQLException {
        try (Connection conn = DbHelper.openConnection()) {
            int orphans = DbHelper.countScalar(conn,
                    "SELECT COUNT(*) FROM employees e LEFT JOIN departments d ON e.department_id = d.id WHERE d.id IS NULL");
            Assert.assertEquals(orphans, 0, "Found orphan employees with missing department FK");
        }
    }

    @Test(description = "Verify zero duplicate employee emails in database")
    public void verifyNoDuplicateEmailsInDatabase() throws SQLException {
        try (Connection conn = DbHelper.openConnection()) {
            int duplicates = DbHelper.countScalar(conn,
                    "SELECT COUNT(*) FROM (SELECT LOWER(email) AS em FROM employees GROUP BY LOWER(email) HAVING COUNT(*) > 1) t");
            Assert.assertEquals(duplicates, 0, "Duplicate employee emails detected in DB");
        }
    }

    @Test(description = "Verify zero NULLs in mandatory employee columns")
    public void verifyNoNullsInMandatoryColumns() throws SQLException {
        try (Connection conn = DbHelper.openConnection()) {
            int nulls = DbHelper.countScalar(conn,
                    "SELECT COUNT(*) FROM employees WHERE first_name IS NULL OR last_name IS NULL " +
                            "OR email IS NULL OR salary IS NULL OR department_id IS NULL OR status IS NULL");
            Assert.assertEquals(nulls, 0, "Found NULL values in mandatory employee columns");
        }
    }
}
