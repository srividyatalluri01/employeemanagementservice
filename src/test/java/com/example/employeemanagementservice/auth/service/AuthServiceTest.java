package com.example.employeemanagementservice.auth.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.employeemanagementservice.auth.dto.AuthTokens;
import com.example.employeemanagementservice.auth.model.User;
import com.example.employeemanagementservice.auth.repository.RefreshTokenRepository;
import com.example.employeemanagementservice.auth.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

        @Mock
        private RefreshTokenRepository refreshTokenRepository;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                passwordEncoder,
                jwtService,
                refreshTokenRepository);
    }

    @Test
    void registerCreatesUserWithDefaultUserRole() {
        when(userRepository.findByUsername("alice"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("password"))
                .thenReturn("encoded-password");

        authService.register("alice", "password", null);

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("password");
    }

    @Test
    void registerRejectsDuplicateUsername() {
        when(userRepository.findByUsername("alice"))
                .thenReturn(Optional.of(new User()));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.register("alice", "password", "USER"));

        assertEquals("Username already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginReturnsAccessAndRefreshTokens() {
        User user = new User("alice", "encoded-password", "USER");
        when(userRepository.findByUsername("alice"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encoded-password"))
                .thenReturn(true);
        when(jwtService.generateAccessToken("alice", "USER"))
                .thenReturn("access-token");
        when(jwtService.generateRefreshToken("alice"))
                .thenReturn("refresh-token");
        when(jwtService.extractTokenId("refresh-token"))
                .thenReturn("refresh-id");
        when(jwtService.extractExpiration("refresh-token"))
                .thenReturn(new java.util.Date(System.currentTimeMillis() + 1000));

        AuthTokens tokens = authService.login("alice", "password");

        assertEquals("access-token", tokens.accessToken());
        assertEquals("refresh-token", tokens.refreshToken());
    }

    @Test
    void loginRejectsInvalidPassword() {
        User user = new User("alice", "encoded-password", "USER");
        when(userRepository.findByUsername("alice"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded-password"))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login("alice", "wrong"));

        assertEquals("Invalid username or password", exception.getMessage());
    }

    @Test
    void refreshRejectsInvalidRefreshToken() {
        when(jwtService.isRefreshTokenValid("invalid-token"))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.refresh("invalid-token"));

        assertEquals("Invalid refresh token", exception.getMessage());
        verify(userRepository, never()).findByUsername(any());
    }
}
