package com.ssg.telcopulse.security;

import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
public class JwtService {

    private final SecretKey secretKey;

    private final long jwtExpiration;

    public JwtService(@Value("${jwt.key.secret}") String secret, @Value("${jwt.key.expiration}") Long jwtExpiration) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);

        this.jwtExpiration = jwtExpiration;
    }

    public String generateToken(UserDetails userDetails) {
        Date now = new Date();

        return Jwts.builder()
                    .subject(userDetails.getUsername())
                    .issuedAt(now)
                    .expiration(new Date(now.getTime() + jwtExpiration))
                    .signWith(secretKey)
                    .compact();
    }

    public boolean isTokenValid(String token) {
        try {
            Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token);
            log.info("Token validated");

            return true;

        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Token is not valid");
            return false;
        }
    }

    public String extractUsername(String token) {
    return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    

}
