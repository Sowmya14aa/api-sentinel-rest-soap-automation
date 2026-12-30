package com.apisentinel.app.dto;

public record UserProfileResponse(
        Long id,
        String email,
        String fullName,
        String role
) {}
