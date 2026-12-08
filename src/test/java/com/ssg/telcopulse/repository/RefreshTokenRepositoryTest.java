package com.ssg.telcopulse.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import com.ssg.telcopulse.model.RefreshToken;
import java.util.Optional;

@DataJpaTest
class RefreshTokenRepositoryTest {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByRefreshToken_WhenTokenExists_ShouldReturnToken() {

        RefreshToken token = new RefreshToken("test-refresh-token", null, Instant.now().plus(7, ChronoUnit.DAYS));

        entityManager.persist(token);
        entityManager.flush();
        entityManager.clear();

        Optional<RefreshToken> result = refreshTokenRepository.findByRefreshToken("test-refresh-token");

        assertTrue(result.isPresent());
        assertEquals("test-refresh-token", result.get().getRefreshToken());
    }

    @Test
    void findByRefreshToken_WhenTokenDoesNotExist_ShouldReturnEmpty() {

        Optional<RefreshToken> result = refreshTokenRepository.findByRefreshToken("invalid-token");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByRefreshToken_WhenMultipleTokensExist_ShouldReturnMatchingToken() {

        RefreshToken token1 = new RefreshToken("token-1", null, Instant.now().plus(7, ChronoUnit.DAYS));

        RefreshToken token2 = new RefreshToken("token-2", null, Instant.now().plus(7, ChronoUnit.DAYS));

        entityManager.persist(token1);
        entityManager.persist(token2);
        entityManager.flush();
        entityManager.clear();

        Optional<RefreshToken> result = refreshTokenRepository.findByRefreshToken("token-2");

        assertTrue(result.isPresent());
        assertEquals("token-2", result.get().getRefreshToken());
    }
}
