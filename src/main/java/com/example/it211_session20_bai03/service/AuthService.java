package com.example.it211_session20_bai03.service;

import com.example.it211_session20_bai03.dto.LoginRequest;
import com.example.it211_session20_bai03.dto.LoginResponse;
import com.example.it211_session20_bai03.dto.RefreshTokenRequest;
import com.example.it211_session20_bai03.entity.AppUser;
import com.example.it211_session20_bai03.entity.UserToken;
import com.example.it211_session20_bai03.repository.AppUserRepository;
import com.example.it211_session20_bai03.repository.UserTokenRepository;
import com.example.it211_session20_bai03.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        UserToken tokenEntity = new UserToken();
        tokenEntity.setRefreshToken(refreshToken);
        tokenEntity.setRevoked(false);
        tokenEntity.setExpired(false);
        tokenEntity.setUser(user);
        tokenEntity.setExpiryDate(new Date(System.currentTimeMillis() + jwtUtil.getRefreshTokenExpirationMs()));
        userTokenRepository.save(tokenEntity);

        return new LoginResponse(accessToken, refreshToken);
    }

    public LoginResponse refresh(RefreshTokenRequest request) {
        UserToken tokenEntity = userTokenRepository
                .findByRefreshTokenAndRevokedFalseAndExpiredFalse(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Invalid or expired refresh token"));

        if (!jwtUtil.validateToken(request.getRefreshToken())) {
            tokenEntity.setExpired(true);
            userTokenRepository.save(tokenEntity);
            throw new RuntimeException("Refresh token is expired");
        }

        AppUser user = tokenEntity.getUser();
        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());

        return new LoginResponse(newAccessToken, tokenEntity.getRefreshToken());
    }

    @Transactional
    public void logout(Long userId) {
        List<UserToken> activeTokens = userTokenRepository
                .findByUserIdAndRevokedFalseAndExpiredFalse(userId);

        activeTokens.forEach(token -> token.setRevoked(true));
        userTokenRepository.saveAll(activeTokens);
    }
}
