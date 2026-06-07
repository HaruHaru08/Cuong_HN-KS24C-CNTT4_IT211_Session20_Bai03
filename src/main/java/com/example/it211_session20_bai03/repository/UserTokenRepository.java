package com.example.it211_session20_bai03.repository;

import com.example.it211_session20_bai03.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshTokenAndRevokedFalseAndExpiredFalse(String refreshToken);
    List<UserToken> findByUserIdAndRevokedFalseAndExpiredFalse(Long userId);
}
