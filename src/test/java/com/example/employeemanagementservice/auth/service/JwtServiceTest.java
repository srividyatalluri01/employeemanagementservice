package com.example.employeemanagementservice.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "my-super-secret-key-for-jwt-authentication-12345");
    }

    @Test
    void accessTokenContainsUsernameRoleAndAccessType() {
        String token = jwtService.generateAccessToken("alice", "ADMIN");

        assertTrue(jwtService.isTokenValid(token));
        assertEquals("alice", jwtService.extractUsername(token));
        assertEquals("ADMIN", jwtService.extractRole(token));
        assertEquals("access", jwtService.extractTokenType(token));
        assertFalse(jwtService.isRefreshTokenValid(token));
    }

    @Test
    void refreshTokenIsAcceptedOnlyAsRefreshToken() {
        String token = jwtService.generateRefreshToken("alice");

        assertTrue(jwtService.isTokenValid(token));
        assertTrue(jwtService.isRefreshTokenValid(token));
        assertEquals("alice", jwtService.extractUsername(token));
        assertEquals("refresh", jwtService.extractTokenType(token));
    }

    @Test
    void malformedTokenIsInvalid() {
        assertFalse(jwtService.isTokenValid("not-a-jwt"));
        assertFalse(jwtService.isRefreshTokenValid("not-a-jwt"));
    }
}
