
package com.hotelmanagement.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.repository.AmenityRepository;

@Service
public class AmenityService {

    private final AmenityRepository amenityRepository;

    public AmenityService(AmenityRepository amenityRepository) {
        this.amenityRepository = amenityRepository;
    }

    public Page<Amenity> getAmenities(String search, int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("amenityId").ascending()
        );

        if (search == null || search.trim().isEmpty()) {
            return amenityRepository.findAll(pageable);
        }

        String searchText = search.trim();

        Integer amenityId = null;

        try {
            amenityId = Integer.parseInt(searchText);
        } catch (NumberFormatException exception) {
            // Search text is not a numeric Amenity ID.
        }

        return amenityRepository
                .findByAmenityIdOrNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        amenityId,
                        searchText,
                        searchText,
                        pageable
                );
    }
}
