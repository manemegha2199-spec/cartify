package com.smartecart.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.smartecart.entity.InventoryReservation;
import com.smartecart.entity.Product;
import com.smartecart.entity.ReservationStatus;
import com.smartecart.repository.InventoryReservationRepository;
import com.smartecart.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservationCleanupService {

    private final InventoryReservationRepository reservationRepository;
    private final ProductRepository productRepository;

    //10 minutes payment wait
    @Scheduled(fixedRate = 60000)
    public void releaseExpiredReservations(){

        List<InventoryReservation> reservations =
                reservationRepository.findByStatus(ReservationStatus.RESERVED);

        for(InventoryReservation r : reservations){

            if(r.getExpiryTime().isBefore(LocalDateTime.now())){

                Product product = r.getProduct();

                product.setQuantity(product.getQuantity() + r.getQuantity());

                productRepository.save(product);

                r.setStatus(ReservationStatus.EXPIRED);

                reservationRepository.save(r);
            }
        }
    }
}