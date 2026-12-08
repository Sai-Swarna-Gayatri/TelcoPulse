package com.ssg.telcopulse.security;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;


class JwtServiceTest {

    private JwtService jwtService;

    // 32-byte test key, Base64 encoded
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "01234567890123456789012345678901"
                    .getBytes(StandardCharsets.UTF_8));

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 60_000L);

        userDetails = User.withUsername("testuser")
                .password("encodedPassword")
                .roles("USER")
                .build();
    }

    // 1. Generate token
    @Test
    void generateToken_shouldReturnJwtToken() {

        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    // 2. Validate a valid token
    @Test
    void isTokenValid_shouldReturnTrue_whenTokenIsValid() {

        String token = jwtService.generateToken(userDetails);

        assertTrue(jwtService.isTokenValid(token));
    }

    // 3. Validate an invalid token
    @Test
    void isTokenValid_shouldReturnFalse_whenTokenIsMalformed() {

        String token = "invalid.jwt.token";

        assertFalse(jwtService.isTokenValid(token));
    }

    // 4. Validate an expired token
    @Test
    void isTokenValid_shouldReturnFalse_whenTokenIsExpired() {

        JwtService expiredJwtService = new JwtService(SECRET, -60_000L);

        String expiredToken = expiredJwtService.generateToken(userDetails);

        assertFalse(jwtService.isTokenValid(expiredToken));
    }

    // 5. Extract username
    @Test
    void extractUsername_shouldReturnUsernameFromToken() {

        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertEquals("testuser", username);
    }
}
