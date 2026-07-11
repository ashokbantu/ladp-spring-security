package com.example.backend.security;

import com.example.backend.config.SecurityProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        SecurityProperties properties = new SecurityProperties(
                new SecurityProperties.Jwt("12345678901234567890123456789012", 60000, 120000, "issuer"),
                new SecurityProperties.Cors(List.of("http://localhost:4200")),
                new SecurityProperties.Auth(5, 1),
                new SecurityProperties.Ldap("ldap://localhost:389", "dc=example,dc=org", "uid={0},ou=people",
                        "ou=people", "(uid={0})", "cn=admin,dc=example,dc=org", "admin", "ou=groups")
        );
        jwtService = new JwtService(properties);
    }

    @Test
    void shouldGenerateAndValidateAccessToken() {
        User user = new User("john", "password", List.of(() -> "ROLE_USER"));

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.extractUsername(token)).isEqualTo("john");
        assertThat(jwtService.extractRoles(token)).contains("ROLE_USER");
    }

    @Test
    void shouldExpireToken() throws InterruptedException {
        SecurityProperties shortLivedProps = new SecurityProperties(
                new SecurityProperties.Jwt("12345678901234567890123456789012", 1000, 5000, "issuer"),
                new SecurityProperties.Cors(List.of("http://localhost:4200")),
                new SecurityProperties.Auth(5, 1),
                new SecurityProperties.Ldap("ldap://localhost:389", "dc=example,dc=org", "uid={0},ou=people",
                        "ou=people", "(uid={0})", "cn=admin,dc=example,dc=org", "admin", "ou=groups")
        );
        JwtService shortLivedJwtService = new JwtService(shortLivedProps);
        User user = new User("john", "password", List.of(() -> "ROLE_USER"));

        String token = shortLivedJwtService.generateAccessToken(user);
        Instant expiry = shortLivedJwtService.extractExpiry(token);

        Thread.sleep(1200);

        assertThat(expiry).isBeforeOrEqualTo(Instant.now());
        assertThat(shortLivedJwtService.isTokenValid(token)).isFalse();
    }
}
