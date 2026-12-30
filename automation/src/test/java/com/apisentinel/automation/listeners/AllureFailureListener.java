package com.apisentinel.automation.listeners;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Captures the latest HTTP/SOAP request and response per thread and attaches
 * them directly to Allure whenever a test fails (API equivalent of screenshots).
 */
public class AllureFailureListener implements ITestListener {

    private static final ThreadLocal<String> LAST_REQUEST = new ThreadLocal<>();
    private static final ThreadLocal<String> LAST_RESPONSE = new ThreadLocal<>();

    public static Filter captureFilter() {
        return (FilterableRequestSpecification req, FilterableResponseSpecification res, FilterContext ctx) -> {
            StringBuilder reqLog = new StringBuilder();
            reqLog.append(req.getMethod()).append(" ").append(req.getURI()).append("\n");
            req.getHeaders().asList().forEach(h -> {
                String val = h.getName().equalsIgnoreCase("Authorization") ? "Bearer <REDACTED>" : h.getValue();
                reqLog.append(h.getName()).append(": ").append(val).append("\n");
            });
            if (req.getBody() != null) {
                reqLog.append("\n").append(req.getBody().toString());
            }
            LAST_REQUEST.set(reqLog.toString());

            Response response = ctx.next(req, res);

            StringBuilder resLog = new StringBuilder();
            resLog.append("Status: ").append(response.getStatusLine()).append("\n");
            resLog.append("Time: ").append(response.getTime()).append(" ms\n");
            response.getHeaders().asList().forEach(h ->
                    resLog.append(h.getName()).append(": ").append(h.getValue()).append("\n"));
            resLog.append("\n").append(response.getBody() != null ? response.getBody().asString() : "");
            LAST_RESPONSE.set(resLog.toString());

            return response;
        };
    }

    public static void clear() {
        LAST_REQUEST.remove();
        LAST_RESPONSE.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String req = LAST_REQUEST.get();
        String res = LAST_RESPONSE.get();
        if (req != null) {
            Allure.addAttachment("Last Request", "text/plain",
                    new ByteArrayInputStream(req.getBytes(StandardCharsets.UTF_8)), ".txt");
        }
        if (res != null) {
            Allure.addAttachment("Last Response", "text/plain",
                    new ByteArrayInputStream(res.getBytes(StandardCharsets.UTF_8)), ".txt");
        }
        clear();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        clear();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        clear();
    }
}
