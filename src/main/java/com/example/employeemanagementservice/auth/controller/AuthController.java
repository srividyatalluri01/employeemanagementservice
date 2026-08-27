package com.example.employeemanagementservice.auth.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.employeemanagementservice.auth.dto.AuthTokens;
import com.example.employeemanagementservice.auth.dto.LoginRequestDTO;
import com.example.employeemanagementservice.auth.dto.RegisterRequestDTO;
import com.example.employeemanagementservice.auth.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final boolean secureCookies;

    public AuthController(
            AuthService authService,
            @Value("${COOKIE_SECURE:false}") boolean secureCookies) {
        this.authService = authService;
        this.secureCookies = secureCookies;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequestDTO request) {

        authService.register(
                request.getUsername(),
                request.getPassword(),
                request.getRole());

        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @Valid @RequestBody LoginRequestDTO request) {

        AuthTokens tokens = authService.login(
                request.getUsername(),
                request.getPassword());

        return tokenResponse(tokens);
    }

    @PostMapping("/refresh")
    public ResponseEntity<String> refresh(
            @CookieValue(value = "refresh_token", required = false)
            String refreshToken) {

        return tokenResponse(authService.refresh(refreshToken));
    }

    private ResponseEntity<String> tokenResponse(AuthTokens tokens) {

        ResponseCookie refreshCookie = ResponseCookie.from(
                        "refresh_token",
                        tokens.refreshToken())
                .httpOnly(true)
                .secure(secureCookies)
                .path("/api/auth")
                .maxAge(60L * 60 * 24 * 7)
                .sameSite(secureCookies ? "Strict" : "Lax")
                .build();

        return ResponseEntity.ok()
                .header("Set-Cookie", refreshCookie.toString())
                .body(tokens.accessToken());
    }
}

