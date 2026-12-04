
package com.hotelmanagement.service;
import java.util.List;
import java.util.stream.Collectors;
import com.hotelmanagement.dto.AmenityPageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.hotelmanagement.dto.AmenityPageResponse;
import com.hotelmanagement.dto.AmenityRequest;
import com.hotelmanagement.dto.AmenityResponse;
import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.repository.AmenityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AmenityService {

    private final AmenityRepository amenityRepository;

    public AmenityService(AmenityRepository amenityRepository) {
        this.amenityRepository = amenityRepository;
    }

    // PAGE 1: Get all amenities with search and pagination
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

    // PAGE 2: Add a new amenity
    public AmenityResponse addAmenity(AmenityRequest request) {

        Amenity amenity = new Amenity();

        amenity.setName(request.getName().trim());
        amenity.setDescription(request.getDescription().trim());

        Amenity savedAmenity = amenityRepository.save(amenity);

        return new AmenityResponse(
                savedAmenity.getAmenityId(),
                savedAmenity.getName(),
                savedAmenity.getDescription()
        );
    }


    // Get an existing amenity by ID for editing
    public AmenityResponse getAmenityById(Integer id) {

        Amenity amenity = amenityRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Amenity not found with ID: " + id
                ));

        return new AmenityResponse(
                amenity.getAmenityId(),
                amenity.getName(),
                amenity.getDescription()
        );
    }

    // Update an existing amenity
    public AmenityResponse updateAmenity(Integer id, AmenityRequest request) {

        Amenity amenity = amenityRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Amenity not found with ID: " + id
                ));

        amenity.setName(request.getName().trim());
        amenity.setDescription(request.getDescription().trim());

        Amenity updatedAmenity = amenityRepository.save(amenity);

        return new AmenityResponse(
                updatedAmenity.getAmenityId(),
                updatedAmenity.getName(),
                updatedAmenity.getDescription()
        );
    }



public AmenityPageResponse getUpdatedAmenities(
        String search, int page, int size) {

    Page<Amenity> amenityPage = getAmenities(search, page, size);

    List<AmenityResponse> records = amenityPage.getContent()
            .stream()
            .map(amenity -> new AmenityResponse(
                    amenity.getAmenityId(),
                    amenity.getName(),
                    amenity.getDescription()
            ))
            .collect(Collectors.toList());

    return new AmenityPageResponse(
            amenityPage.getTotalElements(),
            amenityPage.getNumber(),
            amenityPage.getSize(),
            amenityPage.getTotalPages(),
            records
    );
}

}
