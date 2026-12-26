package com.smartecart.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.smartecart.entity.InventoryReservation;
import com.smartecart.entity.Product;
import com.smartecart.entity.ReservationStatus;
import com.smartecart.repository.InventoryReservationRepository;
import com.smartecart.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryReservationService {

    private final InventoryReservationRepository reservationRepository;
    private final ProductRepository productRepository;

    // Reserve inventory during checkout
    public InventoryReservation reserve(Long userId, Long productId, int qty){

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if(product.getQuantity() < qty){
            throw new RuntimeException("Not enough stock");
        }

        // temporarily reduce stock
        product.setQuantity(product.getQuantity() - qty);
        productRepository.save(product);

        InventoryReservation reservation = new InventoryReservation();

        reservation.setUserId(userId);
        reservation.setProduct(product);
        reservation.setQuantity(qty);
        reservation.setStatus(ReservationStatus.RESERVED);
        reservation.setReservedAt(LocalDateTime.now());
        reservation.setExpiryTime(LocalDateTime.now().plusMinutes(10));

        return reservationRepository.save(reservation);
    }

    // Confirm reservation when payment success
    public void confirmReservation(Long reservationId){

        InventoryReservation reservation =
                reservationRepository.findById(reservationId)
                .orElseThrow();

        reservation.setStatus(ReservationStatus.CONFIRMED);

        reservationRepository.save(reservation);
    }

    // Release stock when payment fails
    public void cancelReservation(Long reservationId){

        InventoryReservation reservation =
                reservationRepository.findById(reservationId)
                .orElseThrow();

        Product product = reservation.getProduct();

        product.setQuantity(product.getQuantity() + reservation.getQuantity());

        productRepository.save(product);

        reservation.setStatus(ReservationStatus.CANCELLED);

        reservationRepository.save(reservation);
    }
}
