package com.apisentinel.automation.tests.auth;

import com.apisentinel.automation.base.BaseRestTest;
import com.apisentinel.automation.config.TestConfig;
import com.apisentinel.automation.models.LoginRequest;
import com.apisentinel.automation.utils.ResponseAssertions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("REST API Automation")
@Feature("Authentication & Profile")
public class AuthTests extends BaseRestTest {

    @Test(description = "ADMIN login returns 200 with Bearer JWT and ADMIN role")
    @Severity(SeverityLevel.BLOCKER)
    public void adminLoginSucceeds() {
        Response res = authClient.login(new LoginRequest(TestConfig.adminEmail(), TestConfig.adminPassword()));

        Assert.assertEquals(res.getStatusCode(), 200);
        ResponseAssertions.assertResponseTimeWithinThreshold(res);
        Assert.assertEquals(res.jsonPath().getString("tokenType"), "Bearer");
        Assert.assertNotNull(res.jsonPath().getString("token"));
        Assert.assertEquals(res.jsonPath().getString("user.role"), "ADMIN");
        Assert.assertEquals(res.jsonPath().getString("user.email"), TestConfig.adminEmail());
    }

    @Test(description = "USER login returns 200 with Bearer JWT and USER role")
    @Severity(SeverityLevel.CRITICAL)
    public void userLoginSucceeds() {
        Response res = authClient.login(new LoginRequest(TestConfig.userEmail(), TestConfig.userPassword()));

        Assert.assertEquals(res.getStatusCode(), 200);
        Assert.assertEquals(res.jsonPath().getString("user.role"), "USER");
    }

    @Test(description = "GET /api/auth/me returns profile for authenticated ADMIN")
    public void getCurrentUserProfileWithValidJwt() {
        Response res = authClient.me(adminToken());

        Assert.assertEquals(res.getStatusCode(), 200);
        ResponseAssertions.assertResponseTimeWithinThreshold(res);
        Assert.assertEquals(res.jsonPath().getString("email"), TestConfig.adminEmail());
        Assert.assertEquals(res.jsonPath().getString("role"), "ADMIN");
    }

    @Test(description = "Login with invalid password returns 401")
    public void loginWithWrongPasswordReturns401() {
        Response res = authClient.login(new LoginRequest(TestConfig.adminEmail(), "WrongPassword!999"));

        Assert.assertEquals(res.getStatusCode(), 401);
        Assert.assertEquals(res.jsonPath().getInt("status"), 401);
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Login with unknown email returns 401")
    public void loginWithUnknownEmailReturns401() {
        Response res = authClient.login(new LoginRequest("nobody@apisentinel.local", "SomePass@123"));

        Assert.assertEquals(res.getStatusCode(), 401);
        ResponseAssertions.assertNoStackTraceLeak(res);
    }
}
