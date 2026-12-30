package com.apisentinel.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiErrorResponse(
        String timestamp,
        int status,
        String error,
        String message,
        String path,
        List<Violation> violations
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Violation(String field, String message) {}
}
