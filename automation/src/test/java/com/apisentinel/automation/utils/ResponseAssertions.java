package com.apisentinel.automation.utils;

import com.apisentinel.automation.config.TestConfig;
import io.restassured.response.Response;
import org.testng.Assert;

public final class ResponseAssertions {

    private ResponseAssertions() {}

    public static void assertResponseTimeWithinThreshold(Response response) {
        long threshold = TestConfig.responseTimeThresholdMs();
        long elapsed = response.getTime();
        Assert.assertTrue(elapsed <= threshold,
                "Response time " + elapsed + " ms exceeded configured threshold " + threshold + " ms");
    }

    public static void assertSecurityHeadersPresent(Response response) {
        Assert.assertEquals(response.getHeader("X-Content-Type-Options"), "nosniff",
                "Missing or invalid X-Content-Type-Options header");
        Assert.assertEquals(response.getHeader("X-Frame-Options"), "DENY",
                "Missing or invalid X-Frame-Options header");
        Assert.assertEquals(response.getHeader("Referrer-Policy"), "no-referrer",
                "Missing or invalid Referrer-Policy header");
        Assert.assertNotNull(response.getHeader("Cache-Control"), "Missing Cache-Control header");
    }

    public static void assertNoStackTraceLeak(Response response) {
        String body = response.getBody() != null ? response.getBody().asString() : "";
        Assert.assertFalse(body.contains("Exception"), "Response body leaked exception detail: " + body);
        Assert.assertFalse(body.contains("at com.apisentinel"), "Response body leaked stack trace");
        Assert.assertFalse(body.contains("SQLException"), "Response body leaked SQL exception");
        Assert.assertFalse(body.contains("org.springframework"), "Response body leaked framework class name");
    }
}
