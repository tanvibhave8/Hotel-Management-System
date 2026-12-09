
package com.hotelmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hotelmanagement.entity.Amenity;

@Repository
public interface AmenityRepository extends JpaRepository<Amenity, Integer> {

    Page<Amenity> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String name, String description, Pageable pageable);

    Page<Amenity> findByAmenityIdOrNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            Integer amenityId,
            String name,
            String description,
            Pageable pageable
    );

}
