package com.ssg.telcopulse.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ssg.telcopulse.model.RefreshToken;


public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long>{

    Optional<RefreshToken> findByRefreshToken(String refreshToken);

}
