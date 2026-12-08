package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {
    Page<Reservation> findByGuestNameContainingIgnoreCaseOrGuestEmailContainingIgnoreCase(
            String guestName, String guestEmail, Pageable pageable);
}
