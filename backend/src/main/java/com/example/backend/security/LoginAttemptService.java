package com.example.backend.security;

import com.example.backend.config.SecurityProperties;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    private final SecurityProperties properties;
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public LoginAttemptService(SecurityProperties properties) {
        this.properties = properties;
    }

    public boolean isBlocked(String username) {
        Attempt attempt = attempts.get(username);
        return attempt != null && attempt.lockedUntil() != null && attempt.lockedUntil().isAfter(Instant.now());
    }

    public void loginSucceeded(String username) {
        attempts.remove(username);
    }

    public void loginFailed(String username) {
        attempts.compute(username, (key, old) -> {
            int count = old == null ? 1 : old.failures() + 1;
            Instant lockedUntil = count >= properties.auth().maxAttempts()
                    ? Instant.now().plusSeconds(properties.auth().lockMinutes() * 60)
                    : null;
            return new Attempt(count, lockedUntil);
        });
    }

    private record Attempt(int failures, Instant lockedUntil) {}
}
