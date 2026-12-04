package com.hotelmanagement.repository;

import com.hotelmanagement.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Integer> {

    List<RoomType> findByTypeNameContainingIgnoreCase(String typeName);

    List<RoomType> findByPricePerNightLessThanEqual(BigDecimal price);

    List<RoomType> findByMaxOccupancyGreaterThanEqual(Integer occupancy);
}