package org.example.lfrs_group_4_oop.feature.identity.api.support;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/**
 * Issues and validates lightweight signed access tokens for browser clients.
 */
public final class AuthTokenService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String TOKEN_PREFIX = "Bearer ";
    private static final Duration TOKEN_TTL = Duration.ofHours(12);
    private static final String NON_PRODUCTION_SECRET = "local-development-token-secret-not-for-production";

    private final SecretKeySpec keySpec;

    public AuthTokenService() {
        this(resolveConfiguredSecret(), isProductionRuntime());
    }

    AuthTokenService(String secret, boolean production) {
        if (production && (secret == null || secret.length() < 32 || NON_PRODUCTION_SECRET.equals(secret))) {
            throw new IllegalStateException("LFRS_AUTH_SECRET must be a unique value of at least 32 characters in production.");
        }
        this.keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
    }

    public String issueToken(User user) {
        long issuedAt = Instant.now().toEpochMilli();
        String payload = user.getId() + "|" + safe(user.getEmail()) + "|" + safe(user.getRole()) + "|" + issuedAt;
        return encode(payload) + "." + sign(payload);
    }

    public Optional<String> resolveRole(String authorizationHeader, String legacyRoleHeader) {
        String bearerToken = extractBearerToken(authorizationHeader);
        if (bearerToken != null) {
            return validateToken(bearerToken).map(TokenClaims::role);
        }
        return Optional.empty();
    }

    private static String resolveConfiguredSecret() {
        String secret = System.getProperty("LFRS_AUTH_SECRET", System.getenv("LFRS_AUTH_SECRET"));
        return secret == null || secret.isBlank() ? NON_PRODUCTION_SECRET : secret;
    }

    private static boolean isProductionRuntime() {
        String profiles = System.getProperty("SPRING_PROFILES_ACTIVE", System.getenv("SPRING_PROFILES_ACTIVE"));
        return profiles != null && java.util.Arrays.stream(profiles.split(","))
                .map(String::trim)
                .anyMatch("prod"::equalsIgnoreCase);
    }

    private Optional<TokenClaims> validateToken(String token) {
        int separator = token.lastIndexOf('.');
        if (separator <= 0 || separator == token.length() - 1) {
            return Optional.empty();
        }

        String payload;
        String signature = token.substring(separator + 1);
        try {
            payload = decode(token.substring(0, separator));
        } catch (IllegalArgumentException _) {
            return Optional.empty();
        }
        if (!MessageDigest.isEqual(sign(payload).getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }

        String[] parts = payload.split("\\|", -1);
        if (parts.length != 4) {
            return Optional.empty();
        }

        long issuedAt;
        try {
            issuedAt = Long.parseLong(parts[3]);
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
        if (Instant.ofEpochMilli(issuedAt).plus(TOKEN_TTL).isBefore(Instant.now())) {
            return Optional.empty();
        }
        if (parts[2].isBlank()) {
            return Optional.empty();
        }
        return Optional.of(new TokenClaims(parts[2]));
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null) {
            return null;
        }
        String trimmed = authorizationHeader.trim();
        if (!trimmed.regionMatches(true, 0, TOKEN_PREFIX, 0, TOKEN_PREFIX.length())) {
            return null;
        }
        String token = trimmed.substring(TOKEN_PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(keySpec);
            byte[] signature = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to sign auth token.", e);
        }
    }

    private String encode(String payload) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String encodedPayload) {
        return new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private record TokenClaims(String role) {
    }
}
