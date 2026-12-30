package com.apisentinel.app.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String TEST_SECRET = "TestSecretKeyForApiSentinelJwtUnitTests2026!";

    @Test
    void generateAndParseValidToken() {
        JwtService service = new JwtService(TEST_SECRET, 60_000L);
        String token = service.generateToken("admin@apisentinel.local", "ADMIN");

        assertNotNull(token);
        assertEquals("admin@apisentinel.local", service.extractEmail(token));
        assertEquals("ADMIN", service.parseClaims(token).get("role", String.class));
    }

    @Test
    void rejectShortSecret() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short", 60_000L));
    }

    @Test
    void rejectExpiredToken() {
        JwtService service = new JwtService(TEST_SECRET, -1_000L);
        String expired = service.generateToken("user@apisentinel.local", "USER");

        assertThrows(JwtException.class, () -> service.parseClaims(expired));
    }
}
