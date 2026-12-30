package com.apisentinel.automation.clients;

import com.apisentinel.automation.config.TestConfig;
import com.apisentinel.automation.listeners.AllureFailureListener;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public class SoapClient {

    public Response getWsdl() {
        return RestAssured.given()
                .filter(AllureFailureListener.captureFilter())
                .when()
                .get(TestConfig.soapWsdlUrl());
    }

    public Response postXml(String soapEnvelopeXml) {
        return RestAssured.given()
                .contentType("text/xml; charset=utf-8")
                .header("SOAPAction", "")
                .body(soapEnvelopeXml)
                .filter(AllureFailureListener.captureFilter())
                .when()
                .post(TestConfig.soapBaseUrl());
    }
}
