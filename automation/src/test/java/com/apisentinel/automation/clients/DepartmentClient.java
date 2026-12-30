package com.apisentinel.automation.clients;

import com.apisentinel.automation.config.TestConfig;
import com.apisentinel.automation.listeners.AllureFailureListener;
import com.apisentinel.automation.models.DepartmentPayload;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class DepartmentClient {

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

    public Response create(String token, DepartmentPayload payload) {
        return spec(token).body(payload).when().post("/api/departments");
    }

    public Response getById(String token, Object id) {
        return spec(token).when().get("/api/departments/" + id);
    }

    public Response listAll(String token) {
        return spec(token).when().get("/api/departments");
    }

    public Response getEmployees(String token, Object id) {
        return spec(token).when().get("/api/departments/" + id + "/employees");
    }
}
