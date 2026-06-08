package com.example.btth_ss21.service;

import com.example.btth_ss21.exception.UnauthorizedException;
import com.example.btth_ss21.model.dto.JwtRes;
import com.example.btth_ss21.model.dto.LoginRequest;
import com.example.btth_ss21.model.dto.RegisterRequest;
import com.example.btth_ss21.model.entity.RefreshToken;
import com.example.btth_ss21.model.entity.Role;
import com.example.btth_ss21.model.entity.Users;
import com.example.btth_ss21.repository.UserRepository;
import com.example.btth_ss21.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtProvider jwtProvider;

    private final RefreshTokenService refreshTokenService;

    public String register(
            RegisterRequest request
    ) {

        if (
                userRepository.existsByUsername(
                        request.getUsername()
                )
        ) {

            throw new RuntimeException(
                    "Username already exists"
            );
        }

        Users user =
                Users.builder()
                        .fullName(
                                request.getFullName()
                        )
                        .username(
                                request.getUsername()
                        )
                        .password(
                                passwordEncoder.encode(
                                        request.getPassword()
                                )
                        )
                        .role(Role.USER)
                        .build();

        userRepository.save(user);

        return "Register Success";
    }

    public JwtRes login(
            LoginRequest request
    ) {

        Users user =
                userRepository
                        .findByUsername(
                                request.getUsername()
                        )
                        .orElseThrow(
                                () ->
                                        new UnauthorizedException(
                                                "User not found"
                                        )
                        );

        boolean match =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword()
                );

        if (!match) {

            throw new UnauthorizedException(
                    "Username or Password Invalid"
            );
        }

        String accessToken =
                jwtProvider.generateToken(
                        user.getUsername()
                );

        RefreshToken refreshToken =
                refreshTokenService
                        .createRefreshToken(
                                user.getId()
                        );

        return JwtRes.builder()
                .fullName(
                        user.getFullName()
                )
                .accessToken(
                        accessToken
                )
                .refreshToken(
                        refreshToken.getToken()
                )
                .role(
                        user.getRole().name()
                )
                .build();
    }
}