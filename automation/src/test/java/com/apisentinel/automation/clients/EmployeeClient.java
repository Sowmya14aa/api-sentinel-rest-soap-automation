package com.apisentinel.automation.clients;

import com.apisentinel.automation.config.TestConfig;
import com.apisentinel.automation.listeners.AllureFailureListener;
import com.apisentinel.automation.models.EmployeePayload;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

public class EmployeeClient {

    private RequestSpecification spec(String token) {
        RequestSpecification req = RestAssured.given()
                .baseUri(TestConfig.apiBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .filter(AllureFailureListener.captureFilter());
        if (token != null) {
            req.header("Authorization", "Bearer " + token);
        }
        return req;
    }

    public Response create(String token, EmployeePayload payload) {
        return spec(token).body(payload).when().post("/api/employees");
    }

    public Response createRaw(String token, String rawBody, String contentType) {
        RequestSpecification req = RestAssured.given()
                .baseUri(TestConfig.apiBaseUrl())
                .contentType(contentType)
                .accept(ContentType.JSON)
                .filter(AllureFailureListener.captureFilter());
        if (token != null) {
            req.header("Authorization", "Bearer " + token);
        }
        return req.body(rawBody).when().post("/api/employees");
    }

    public Response getById(String token, Object id) {
        return spec(token).when().get("/api/employees/" + id);
    }

    public Response list(String token, Map<String, Object> queryParams) {
        RequestSpecification req = spec(token);
        if (queryParams != null) {
            req.queryParams(queryParams);
        }
        return req.when().get("/api/employees");
    }

    public Response update(String token, Object id, EmployeePayload payload) {
        return spec(token).body(payload).when().put("/api/employees/" + id);
    }

    public Response delete(String token, Object id) {
        return spec(token).when().delete("/api/employees/" + id);
    }

    public Response patchUnsupported(String token, Object id) {
        return spec(token).body("{}").when().patch("/api/employees/" + id);
    }
}
