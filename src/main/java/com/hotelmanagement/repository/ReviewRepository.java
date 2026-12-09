package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByReservation_ReservationId(Integer reservationId);
}