package com.smartecart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartecart.entity.InventoryReservation;
import com.smartecart.entity.ReservationStatus;

public interface InventoryReservationRepository
        extends JpaRepository<InventoryReservation,Long>{

    List<InventoryReservation> findByStatus(ReservationStatus status);
}