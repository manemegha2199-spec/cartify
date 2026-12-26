package com.smartecart.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartecart.dtos.WishlistItemDTO;
import com.smartecart.entity.Product;
import com.smartecart.entity.User;
import com.smartecart.entity.WishlistItem;
import com.smartecart.repository.ProductRepository;
import com.smartecart.repository.UserRepository;
import com.smartecart.repository.WishlistRepository;
import com.smartecart.util.DtoMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final DtoMapper dtoMapper;
    private final WishlistDataManager wishlistDataManager; // ⭐ Inject Manager

    public WishlistItemDTO addToWishlist(String username, Long productId){
        User user = userRepository.findByUsername(username).orElseThrow();
        Product product = productRepository.findById(productId).orElseThrow();

        // Business Validation
        List<WishlistItemDTO> existing = wishlistDataManager.getCachedWishlist(user);
        if(existing.stream().anyMatch(item -> item.getProduct().getId().equals(productId))){
            throw new RuntimeException("Product already in wishlist");
        }

        WishlistItem item = new WishlistItem();
        item.setUser(user);
        item.setProduct(product);
        
        WishlistItem savedItem = wishlistRepository.save(item);
        
        // ⭐ Trigger Cache Eviction via Manager
        wishlistDataManager.evictWishlistCache(username);
        
        return dtoMapper.toWishlistItemDTO(savedItem);
    }

    public List<WishlistItemDTO> getWishlist(String username){
        User user = userRepository.findByUsername(username).orElseThrow();
        // ⭐ Fetch from Cache Manager
        return wishlistDataManager.getCachedWishlist(user);
    }

    public void removeFromWishlist(String username, Long id){
        wishlistRepository.deleteById(id);
        // ⭐ Trigger Cache Eviction via Manager
        wishlistDataManager.evictWishlistCache(username);
    }
}