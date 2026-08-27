package com.example.employeemanagementservice.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.employeemanagementservice.auth.dto.AuthTokens;
import com.example.employeemanagementservice.auth.model.RefreshToken;
import com.example.employeemanagementservice.auth.model.User;
import com.example.employeemanagementservice.auth.repository.RefreshTokenRepository;
import com.example.employeemanagementservice.auth.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenRepository refreshTokenRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public void register(String username, String password, String role) {

        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        String normalizedRole = role == null || role.isBlank()
                ? "USER"
                : role.toUpperCase();

        if (!normalizedRole.equals("USER") &&
                !normalizedRole.equals("ADMIN")) {
            throw new RuntimeException("Role must be USER or ADMIN");
        }

        User user = new User(
                username,
                passwordEncoder.encode(password),
                normalizedRole);

        userRepository.save(user);
    }

    public AuthTokens login(String username, String password) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        "Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        return createTokens(user);
    }

    @Transactional
    public AuthTokens refresh(String refreshToken) {

        if (!jwtService.isRefreshTokenValid(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String tokenId = jwtService.extractTokenId(refreshToken);
        RefreshToken storedToken = refreshTokenRepository
            .findByTokenIdAndRevokedFalse(tokenId)
            .filter(token -> token.getExpiresAt().isAfter(java.time.Instant.now()))
            .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        storedToken.revoke();
        String username = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        return createTokens(user);
    }

    private AuthTokens createTokens(User user) {

        String accessToken = jwtService.generateAccessToken(
            user.getUsername(),
            user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());

        refreshTokenRepository.save(new RefreshToken(
            jwtService.extractTokenId(refreshToken),
            user.getUsername(),
            jwtService.extractExpiration(refreshToken).toInstant()));

        return new AuthTokens(accessToken, refreshToken);
    }
}
