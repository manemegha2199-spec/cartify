package com.smartecart.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.smartecart.entity.InventoryReservation;
import com.smartecart.service.InventoryReservationService;
import com.smartecart.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final InventoryReservationService reservationService;
    private final UserRepository userRepository;

    @PostMapping("/{productId}")
    public InventoryReservation reserve(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long productId,
            @RequestParam int qty){

        Long userId = userRepository.findByUsername(user.getUsername())
                .orElseThrow().getId();

        return reservationService.reserve(userId, productId, qty);
    }

    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id){

        reservationService.confirmReservation(id);

        return "Reservation confirmed";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id){

        reservationService.cancelReservation(id);

        return "Reservation cancelled";
    }
}