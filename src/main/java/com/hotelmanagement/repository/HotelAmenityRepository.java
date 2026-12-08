
package com.hotelmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hotelmanagement.entity.HotelAmenity;
import com.hotelmanagement.entity.HotelAmenityId;

@Repository
public interface HotelAmenityRepository
        extends JpaRepository<HotelAmenity, HotelAmenityId> {

    List<HotelAmenity> findByAmenity_AmenityId(Integer amenityId);
    List<HotelAmenity> findByHotel_HotelId(Integer hotelId);
}
