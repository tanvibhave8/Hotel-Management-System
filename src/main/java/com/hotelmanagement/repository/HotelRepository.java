package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Hotel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Integer> {

    // Search by hotel name
    List<Hotel> findByNameContainingIgnoreCase(String name);

    // Search by hotel location
    List<Hotel> findByLocationContainingIgnoreCase(String location);
    Page<Hotel> findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(String name,String location,Pageable pageable);
}
