package com.example.backend.dto;

import java.util.List;

public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresInMs,
                           String username, List<String> roles) {
}
