package com.hotelmanagement.repository;

import com.hotelmanagement.entity.HotelAmenity;
import com.hotelmanagement.entity.HotelAmenity.HotelAmenityKey;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelAmenityRepository
        extends JpaRepository<HotelAmenity, HotelAmenityKey> {

    List<HotelAmenity> findByHotelId(Integer hotelId);
}