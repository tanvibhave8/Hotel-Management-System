package com.hotelmanagement.repository;

import com.hotelmanagement.entity.RoomType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Integer> {

    Page<RoomType> findByTypeNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String typeName,
            String description,
            Pageable pageable
    );

    Page<RoomType> findByPricePerNightLessThanEqual(
            BigDecimal price,
            Pageable pageable
    );

    Page<RoomType> findByMaxOccupancyGreaterThanEqual(
            Integer occupancy,
            Pageable pageable
    );
}
