package com.ssg.telcopulse.security;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.MessageDigest;
import java.util.Base64;
import java.security.SecureRandom;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ssg.telcopulse.exception.RefreshTokenException;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.RefreshToken;
import com.ssg.telcopulse.repository.RefreshTokenRepository;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenExpiry;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
        @Value("${jwt.refresh.token.expiration}") long refreshTokenExpiry) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpiry = refreshTokenExpiry;
    }

    private String hashToken(String token)
    {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            log.info("Refresh token hash created successfully");
            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public RefreshToken createRefreshToken(AppUser user)
    {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder().withoutPadding()
                            .encodeToString(randomBytes);
        
        RefreshToken refreshToken = new RefreshToken(hashToken(token),user,Instant.now().plusMillis(refreshTokenExpiry));
        refreshToken.setRawToken(token);

        return refreshTokenRepository.save(refreshToken);
    }

    public AppUser getNewJwtToken(String refreshToken)
    {
        RefreshToken token = refreshTokenRepository.findByRefreshToken(hashToken(refreshToken))
                    .orElseThrow(()->new RefreshTokenException("RefreshToken not available"));
        
        if(token.getExpiryDate().isBefore(Instant.now()))
        {
            throw new RefreshTokenException("Refresh token is expired");
        }    
        if(token.isRevoked())
        {
              throw new RefreshTokenException("Refresh token is revoked"); 
        }
        log.info("Refresh token validated");
        return token.getUser();     
    }

}
