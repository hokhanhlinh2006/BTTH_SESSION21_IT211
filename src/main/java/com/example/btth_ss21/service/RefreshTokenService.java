package com.example.btth_ss21.service;

import com.example.btth_ss21.exception.TokenRefreshException;
import com.example.btth_ss21.model.entity.RefreshToken;
import com.example.btth_ss21.model.entity.Users;
import com.example.btth_ss21.repository.RefreshTokenRepository;
import com.example.btth_ss21.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    private final UserRepository userRepository;

    private final Long refreshDuration =
            604800000L;

    public RefreshToken createRefreshToken(
            Long userId
    ) {

        Users user =
                userRepository
                        .findById(userId)
                        .orElseThrow();

        RefreshToken refreshToken =
                RefreshToken.builder()
                        .token(
                                UUID.randomUUID()
                                        .toString()
                        )
                        .user(user)
                        .revoked(false)
                        .expiryDate(
                                Instant.now()
                                        .plusMillis(
                                                refreshDuration
                                        )
                        )
                        .build();

        return refreshTokenRepository
                .save(refreshToken);
    }

    public RefreshToken verifyExpiration(
            RefreshToken token
    ) {

        if (
                token.getExpiryDate()
                        .compareTo(
                                Instant.now()
                        ) < 0
        ) {

            refreshTokenRepository
                    .delete(token);

            throw new TokenRefreshException(
                    "Refresh Token Expired"
            );
        }

        if (
                token.isRevoked()
        ) {

            throw new TokenRefreshException(
                    "Refresh Token Revoked"
            );
        }

        return token;
    }
}