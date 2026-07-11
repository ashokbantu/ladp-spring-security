package com.example.backend.controller;

import com.example.backend.auth.RefreshTokenService;
import com.example.backend.dto.AuthResponse;
import com.example.backend.dto.RefreshRequest;
import com.example.backend.exception.UnauthorizedException;
import com.example.backend.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        if (!jwtService.isTokenValid(request.refreshToken())) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        String username = jwtService.extractUsername(request.refreshToken());
        if (!refreshTokenService.isValid(request.refreshToken(), username)) {
            throw new UnauthorizedException("Invalid refresh token");
        }

        User user = new User(username, "N/A", jwtService.extractRoles(request.refreshToken()).stream()
                .map(SimpleGrantedAuthority::new).toList());
        String accessToken = jwtService.generateAccessToken(user);
        AuthResponse authResponse = new AuthResponse(
                accessToken,
                request.refreshToken(),
                "Bearer",
                jwtService.extractExpiry(accessToken).toEpochMilli() - Instant.now().toEpochMilli(),
                username,
                jwtService.extractRoles(accessToken)
        );
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        refreshTokenService.invalidate(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
