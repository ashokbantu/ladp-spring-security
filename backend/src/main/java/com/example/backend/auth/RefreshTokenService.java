package com.example.backend.auth;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RefreshTokenService {
    private final Map<String, RefreshTokenRecord> activeRefreshTokens = new ConcurrentHashMap<>();

    public void store(String token, String username, Instant expiresAt) {
        activeRefreshTokens.put(token, new RefreshTokenRecord(username, expiresAt));
    }

    public boolean isValid(String token, String username) {
        RefreshTokenRecord record = activeRefreshTokens.get(token);
        return record != null
                && record.username().equals(username)
                && record.expiresAt().isAfter(Instant.now());
    }

    public void invalidate(String token) {
        activeRefreshTokens.remove(token);
    }

    public record RefreshTokenRecord(String username, Instant expiresAt) {
    }
}
