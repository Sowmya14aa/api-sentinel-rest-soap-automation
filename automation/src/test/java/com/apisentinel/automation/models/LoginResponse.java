package com.apisentinel.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LoginResponse(
        String token,
        String tokenType,
        long expiresInMs,
        UserProfile user
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserProfile(Long id, String email, String fullName, String role) {}
}
