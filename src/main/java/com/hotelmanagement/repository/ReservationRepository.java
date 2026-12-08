
package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import org.springframework.data.domain.*;
import java.time.LocalDate;

public interface ReservationRepository
        extends JpaRepository<Reservation, Integer> {

    List<Reservation> findByRoomId(Integer roomId);

    List<Reservation> findByGuestEmail(String guestEmail);

    List<Reservation> findByRoomIdAndCheckInDateLessThanAndCheckOutDateGreaterThan(
            Integer roomId,
            LocalDate checkOutDate,
            LocalDate checkInDate
    );
    Page<Reservation> findByGuestNameContainingIgnoreCaseOrGuestEmailContainingIgnoreCase(String name,String email,Pageable pageable);
}
