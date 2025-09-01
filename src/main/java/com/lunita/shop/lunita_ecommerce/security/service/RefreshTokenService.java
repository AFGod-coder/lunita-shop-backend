package com.lunita.shop.lunita_ecommerce.security.service;

import com.lunita.shop.lunita_ecommerce.model.User;
import com.lunita.shop.lunita_ecommerce.repository.RefreshTokenRepository;
import com.lunita.shop.lunita_ecommerce.repository.UserRepository;
import com.lunita.shop.lunita_ecommerce.security.jwt.RefreshToken;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenService {

    @Value("${application.security.jwt.refresh-token.expiration}")
    private Long refreshTokenExpiration;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        revokeAllUserTokens(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshTokenExpiration))
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expirado");
        }

        if (token.isRevoked()) {
            throw new RuntimeException("Refresh token revocado");
        }

        return token;
    }

    @Transactional
    public void revokeAllUserTokens(User user) {
        List<RefreshToken> validTokens = refreshTokenRepository.findAllValidTokensByUser(user.getId());
        validTokens.forEach(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    @Transactional
    public void revokeToken(String token) {
        RefreshToken refreshToken = findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token no encontrado"));
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }
}