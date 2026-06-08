package com.example.btth_ss21.repository;

import com.example.btth_ss21.model.entity.RefreshToken;
import com.example.btth_ss21.model.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(Users user);
}