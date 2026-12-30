package com.apisentinel.automation.base;

import com.apisentinel.automation.clients.AuthClient;
import com.apisentinel.automation.clients.DepartmentClient;
import com.apisentinel.automation.clients.EmployeeClient;
import com.apisentinel.automation.config.TestConfig;
import com.apisentinel.automation.models.LoginRequest;
import com.apisentinel.automation.models.LoginResponse;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeSuite;

public abstract class BaseRestTest {

    protected final AuthClient authClient = new AuthClient();
    protected final DepartmentClient departmentClient = new DepartmentClient();
    protected final EmployeeClient employeeClient = new EmployeeClient();

    private static volatile String cachedAdminToken;
    private static volatile String cachedUserToken;

    @BeforeSuite(alwaysRun = true)
    public void warmUpSessionTokens() {
        adminToken();
    }

    protected String adminToken() {
        if (cachedAdminToken == null) {
            synchronized (BaseRestTest.class) {
                if (cachedAdminToken == null) {
                    cachedAdminToken = loginAndExtractToken(TestConfig.adminEmail(), TestConfig.adminPassword());
                }
            }
        }
        return cachedAdminToken;
    }

    protected String userToken() {
        if (cachedUserToken == null) {
            synchronized (BaseRestTest.class) {
                if (cachedUserToken == null) {
                    cachedUserToken = loginAndExtractToken(TestConfig.userEmail(), TestConfig.userPassword());
                }
            }
        }
        return cachedUserToken;
    }

    protected Long firstDepartmentId() {
        Response res = departmentClient.listAll(adminToken());
        Assert.assertEquals(res.getStatusCode(), 200, "Failed to list departments");
        return res.jsonPath().getLong("[0].id");
    }

    protected Long secondDepartmentId() {
        Response res = departmentClient.listAll(adminToken());
        Assert.assertEquals(res.getStatusCode(), 200, "Failed to list departments");
        return res.jsonPath().getLong("[1].id");
    }

    private String loginAndExtractToken(String email, String password) {
        Response response = authClient.login(new LoginRequest(email, password));
        Assert.assertEquals(response.getStatusCode(), 200, "Setup login failed for " + email);
        LoginResponse login = response.as(LoginResponse.class);
        Assert.assertNotNull(login.token(), "JWT token was null for " + email);
        return login.token();
    }
}
