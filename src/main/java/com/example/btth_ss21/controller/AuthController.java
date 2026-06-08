package com.example.btth_ss21.controller;

import com.example.btth_ss21.model.dto.*;
import com.example.btth_ss21.model.entity.RefreshToken;
import com.example.btth_ss21.model.entity.Users;
import com.example.btth_ss21.repository.RefreshTokenRepository;
import com.example.btth_ss21.repository.UserRepository;
import com.example.btth_ss21.security.jwt.JwtProvider;
import com.example.btth_ss21.service.AuthService;
import com.example.btth_ss21.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final RefreshTokenService refreshTokenService;

    private final RefreshTokenRepository refreshTokenRepository;

    private final UserRepository userRepository;

    private final JwtProvider jwtProvider;

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request
    ) {

        return ResponseEntity.ok(
                authService.register(request)
        );
    }

    @PostMapping("/login")
    public ResponseEntity<JwtRes> login(
            @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(
            @RequestBody
            TokenRefreshRequest request
    ) {

        RefreshToken refreshToken =
                refreshTokenRepository
                        .findByToken(
                                request.getRefreshToken()
                        )
                        .orElseThrow(
                                () ->
                                        new RuntimeException(
                                                "Refresh Token Not Found"
                                        )
                        );

        refreshTokenService
                .verifyExpiration(refreshToken);

        Users user =
                refreshToken.getUser();

        String newAccessToken =
                jwtProvider.generateToken(
                        user.getUsername()
                );

        return ResponseEntity.ok(
                TokenRefreshResponse
                        .builder()
                        .accessToken(
                                newAccessToken
                        )
                        .refreshToken(
                                refreshToken.getToken()
                        )
                        .build()
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String username =
                authentication.getName();

        Users user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow();

        refreshTokenRepository
                .deleteByUser(user);

        return ResponseEntity.ok(
                "Logout Success"
        );
    }
}
