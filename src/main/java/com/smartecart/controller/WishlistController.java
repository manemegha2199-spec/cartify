package com.smartecart.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.smartecart.dtos.WishlistItemDTO;
import com.smartecart.service.WishlistService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/{productId}")
    public ResponseEntity<WishlistItemDTO> add(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long productId){

        return ResponseEntity.ok(wishlistService.addToWishlist(user.getUsername(), productId));
    }

    @GetMapping
    public ResponseEntity<List<WishlistItemDTO>> get(
            @AuthenticationPrincipal UserDetails user){

        return ResponseEntity.ok(wishlistService.getWishlist(user.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> remove(@AuthenticationPrincipal UserDetails user,
    		@PathVariable Long id){

    	wishlistService.removeFromWishlist(user.getUsername(), id);
        return ResponseEntity.ok("Removed from wishlist");
    }
}