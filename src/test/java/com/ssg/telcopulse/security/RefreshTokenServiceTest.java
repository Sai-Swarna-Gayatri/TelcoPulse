package com.ssg.telcopulse.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ssg.telcopulse.exception.RefreshTokenException;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.RefreshToken;
import com.ssg.telcopulse.repository.RefreshTokenRepository;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private RefreshTokenService refreshTokenService;

    private static final long EXPIRY = 604800000L; // 7 days

    @BeforeEach
    void setUp() {
        refreshTokenService =
                new RefreshTokenService(refreshTokenRepository, EXPIRY);
    }

    // 1. Create refresh token successfully
    @Test
    void createRefreshToken_shouldCreateAndSaveRefreshToken() {

        AppUser user = new AppUser("AdminUser","EncodedPass");

        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Instant beforeCreation = Instant.now();

        RefreshToken result =
                refreshTokenService.createRefreshToken(user);

        Instant afterCreation = Instant.now();

        assertNotNull(result);
        assertNotNull(result.getRawToken());
        assertNotNull(result.getRefreshToken());
        assertNotNull(result.getExpiryDate());

        // Raw token should be different from stored hash
        assertNotEquals(result.getRawToken(), result.getRefreshToken());

        // Verify raw token represents 32 random bytes
        byte[] decodedToken = Base64.getUrlDecoder()
                .decode(result.getRawToken());

        assertEquals(32, decodedToken.length);

        // Verify expiry
        assertTrue(result.getExpiryDate().isAfter(beforeCreation));
        assertTrue(result.getExpiryDate().isBefore(
                afterCreation.plusMillis(EXPIRY)));

        assertSame(user, result.getUser());

        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    // 2. Get user using valid refresh token
    @Test
    void getNewJwtToken_shouldReturnUser_whenRefreshTokenIsValid() {

        String rawToken = "my-refresh-token";
        AppUser user = new AppUser("AdminUser","EncodedPass");

        RefreshToken refreshToken = new RefreshToken(
                calculateHash(rawToken),
                user,
                Instant.now().plusSeconds(300));

        when(refreshTokenRepository.findByRefreshToken(
                calculateHash(rawToken)))
                .thenReturn(Optional.of(refreshToken));

        AppUser result =
                refreshTokenService.getNewJwtToken(rawToken);

        assertSame(user, result);

        verify(refreshTokenRepository)
                .findByRefreshToken(calculateHash(rawToken));
    }

    // 3. Refresh token does not exist
    @Test
    void getNewJwtToken_shouldThrowException_whenTokenDoesNotExist() {

        String rawToken = "unknown-token";

        when(refreshTokenRepository.findByRefreshToken(
                calculateHash(rawToken)))
                .thenReturn(Optional.empty());

        RefreshTokenException exception = assertThrows(
                RefreshTokenException.class,
                () -> refreshTokenService.getNewJwtToken(rawToken));

        assertEquals("RefreshToken not available",
                exception.getMessage());
    }

    // 4. Refresh token is expired
    @Test
    void getNewJwtToken_shouldThrowException_whenTokenIsExpired() {

        String rawToken = "expired-token";

        RefreshToken refreshToken = new RefreshToken(
                calculateHash(rawToken),
                new AppUser("AdminUser","EncodedPass"),
                Instant.now().minusSeconds(60));

        when(refreshTokenRepository.findByRefreshToken(
                calculateHash(rawToken)))
                .thenReturn(Optional.of(refreshToken));

        RefreshTokenException exception = assertThrows(
                RefreshTokenException.class,
                () -> refreshTokenService.getNewJwtToken(rawToken));

        assertEquals("Refresh token is expired",
                exception.getMessage());
    }

    // 5. Refresh token is revoked
    @Test
    void getNewJwtToken_shouldThrowException_whenTokenIsRevoked() {

        String rawToken = "revoked-token";

        RefreshToken refreshToken = new RefreshToken(
                calculateHash(rawToken),
                new AppUser("AdminUser","EncodedPass"),
                Instant.now().plusSeconds(300));

        refreshToken.setRevoked(true);

        when(refreshTokenRepository.findByRefreshToken(
                calculateHash(rawToken)))
                .thenReturn(Optional.of(refreshToken));

        RefreshTokenException exception = assertThrows(
                RefreshTokenException.class,
                () -> refreshTokenService.getNewJwtToken(rawToken));

        assertEquals("Refresh token is revoked",
                exception.getMessage());
    }

    // Helper method to independently verify SHA-256 hashing
    private String calculateHash(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}

