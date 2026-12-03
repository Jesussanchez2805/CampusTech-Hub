package com.campustech.hub.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.campustech.hub.model.Role;
import com.campustech.hub.model.User;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = "campustech-hub-super-secure-jwt-test-secret-key-2026";

    @Test
    void shouldGenerateAndValidateJwtToken() {
        JwtService jwtService = new JwtService(SECRET, 3600000L);
        User user = new User("Jesus Sanchez", "jesus@campustech.edu", "encoded", Role.ADMIN);
        CustomUserDetails details = new CustomUserDetails(user);

        String token = jwtService.generateToken(details);

        assertEquals("jesus@campustech.edu", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, details));
    }

    @Test
    void shouldRejectTamperedOrExpiredToken() {
        JwtService jwtService = new JwtService(SECRET, -1000L);
        User user = new User("Juan Montoya", "juan@campustech.edu", "encoded", Role.USER);
        CustomUserDetails details = new CustomUserDetails(user);

        String expiredToken = jwtService.generateToken(details);

        assertFalse(jwtService.isTokenValid(expiredToken, details));
        assertFalse(jwtService.isTokenValid("invalid.jwt.token", details));
    }
}
