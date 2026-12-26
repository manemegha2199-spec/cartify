package com.smartecart.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartecart.entity.BlacklistedToken;

public interface BlacklistedTokenRepository
        extends JpaRepository<BlacklistedToken, Long> {

    Optional<BlacklistedToken> findByToken(String token);

}