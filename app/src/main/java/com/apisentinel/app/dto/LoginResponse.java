package com.apisentinel.app.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresInMs,
        UserProfileResponse user
) {}
