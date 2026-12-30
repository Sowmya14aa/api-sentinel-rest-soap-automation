package com.apisentinel.automation.clients;

import com.apisentinel.automation.config.TestConfig;
import com.apisentinel.automation.listeners.AllureFailureListener;
import com.apisentinel.automation.models.LoginRequest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class AuthClient {

    private RequestSpecification spec() {
        return RestAssured.given()
                .baseUri(TestConfig.apiBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .filter(AllureFailureListener.captureFilter());
    }

    public Response login(LoginRequest request) {
        return spec()
                .body(request)
                .when()
                .post("/api/auth/login");
    }

    public Response loginRaw(String rawJson) {
        return spec()
                .body(rawJson)
                .when()
                .post("/api/auth/login");
    }

    public Response me(String bearerToken) {
        RequestSpecification req = spec();
        if (bearerToken != null) {
            req.header("Authorization", "Bearer " + bearerToken);
        }
        return req.when().get("/api/auth/me");
    }
}
