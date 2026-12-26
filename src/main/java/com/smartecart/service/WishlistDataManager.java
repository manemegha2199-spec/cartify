package com.smartecart.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import com.smartecart.dtos.WishlistItemDTO;
import com.smartecart.entity.User;
import com.smartecart.repository.WishlistRepository;
import com.smartecart.util.DtoMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WishlistDataManager {

    private final WishlistRepository wishlistRepository;
    private final DtoMapper dtoMapper;

    // ⭐ Centralized Cache Fetch
    @Cacheable(value = "wishlists", key = "#user.username")
    public List<WishlistItemDTO> getCachedWishlist(User user) {
        return wishlistRepository.findByUser(user).stream()
                .map(dtoMapper::toWishlistItemDTO)
                .collect(Collectors.toList());
    }

    // ⭐ Centralized Cache Eviction
    @CacheEvict(value = "wishlists", key = "#username")
    public void evictWishlistCache(String username) {
        // Spring AOP intercepts this and clears the Redis key for this user
    }
}