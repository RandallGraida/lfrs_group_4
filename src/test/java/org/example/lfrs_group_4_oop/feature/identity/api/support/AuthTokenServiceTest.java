package org.example.lfrs_group_4_oop.feature.identity.api.support;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthTokenServiceTest {

    private final AuthTokenService authTokenService = new AuthTokenService();

    @Test
    void issueTokenAndResolveBearerRole() {
        User user = new User(7, "Admin", "admin@example.com", "password", "Administrator");

        String token = authTokenService.issueToken(user);

        assertFalse(token.isBlank());
        assertEquals("Administrator", authTokenService.resolveRole("Bearer " + token, null).orElseThrow());
    }

    @Test
    void resolveRoleFallsBackToLegacyHeaderForDesktopClient() {
        assertEquals("Standard User", authTokenService.resolveRole(null, "Standard User").orElseThrow());
    }

    @Test
    void resolveRoleRejectsTamperedToken() {
        assertTrue(authTokenService.resolveRole("Bearer fake.token.value", null).isEmpty());
    }
}
