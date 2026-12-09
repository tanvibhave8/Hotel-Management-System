
package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Hotel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Integer> {

    // Search by hotel name OR location
    Page<Hotel> findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(
            String name,
            String location,
            Pageable pageable
    );

    // Search by hotel ID
    Optional<Hotel> findByHotelId(Integer hotelId);
}
