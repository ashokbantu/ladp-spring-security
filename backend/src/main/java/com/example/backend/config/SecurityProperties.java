package com.example.backend.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app")
public record SecurityProperties(
        Jwt jwt,
        Cors cors,
        Auth auth,
        Ldap ldap
) {
    public record Jwt(
            @NotBlank String secret,
            @Min(1000) long accessExpirationMs,
            @Min(1000) long refreshExpirationMs,
            @NotBlank String issuer
    ) {}

    public record Cors(List<String> allowedOrigins) {}

    public record Auth(@Min(1) int maxAttempts, @Min(1) long lockMinutes) {}

    public record Ldap(
            @NotBlank String url,
            @NotBlank String baseDn,
            String userDnPattern,
            @NotBlank String userSearchBase,
            @NotBlank String userSearchFilter,
            String managerDn,
            String managerPassword,
            @NotBlank String groupSearchBase
    ) {}
}
