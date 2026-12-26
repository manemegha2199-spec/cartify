package com.smartecart.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.smartecart.entity.BlacklistedToken;
import com.smartecart.repository.BlacklistedTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final BlacklistedTokenRepository repository;

    public void blacklistToken(String token) {

        BlacklistedToken blacklisted = new BlacklistedToken();

        blacklisted.setToken(token);
        blacklisted.setExpiryDate(LocalDateTime.now().plusHours(1));

        repository.save(blacklisted);
    }

    public boolean isBlacklisted(String token) {

        return repository.findByToken(token).isPresent();

    }
}