
package com.hotelmanagement.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.hotelmanagement.dto.AmenityPageResponse;
import com.hotelmanagement.dto.AmenityRequest;
import com.hotelmanagement.dto.AmenityResponse;
import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.repository.AmenityRepository;

@Service
public class AmenityService {

    private final AmenityRepository amenityRepository;

    private static final List<Integer> ALLOWED_PAGE_SIZES =
            List.of(5, 10, 20, 50);

    public AmenityService(AmenityRepository amenityRepository) {
        this.amenityRepository = amenityRepository;
    }

    // GET: Get all amenities with search and pagination
    public Page<Amenity> getAmenities(
            String search, int page, int size) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (!ALLOWED_PAGE_SIZES.contains(size)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be 5, 10, 20 or 50"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("amenityId").ascending()
        );

        if (search == null || search.trim().isEmpty()) {
            return amenityRepository.findAll(pageable);
        }

        String searchText = search.trim();

        return amenityRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        searchText,
                        searchText,
                        pageable
                );
    }

    // POST: Add a new amenity
    public AmenityResponse addAmenity(AmenityRequest request) {

        Amenity amenity = new Amenity();

        amenity.setName(request.getName().trim());
        amenity.setDescription(request.getDescription().trim());

        Amenity savedAmenity = amenityRepository.save(amenity);

        return convertToResponse(savedAmenity);
    }

    // PUT: Update an existing amenity
    public AmenityResponse updateAmenity(
            Integer id, AmenityRequest request) {

        Amenity amenity = amenityRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Amenity not found with ID: " + id
                ));

        amenity.setName(request.getName().trim());
        amenity.setDescription(request.getDescription().trim());

        Amenity updatedAmenity = amenityRepository.save(amenity);

        return convertToResponse(updatedAmenity);
    }

    // GET: Get amenities with search and pagination response
    public AmenityPageResponse getUpdatedAmenities(
            String search, int page, int size) {

        Page<Amenity> amenityPage =
                getAmenities(search, page, size);

        List<AmenityResponse> records =
                amenityPage.getContent()
                        .stream()
                        .map(this::convertToResponse)
                        .collect(Collectors.toList());

        return new AmenityPageResponse(
                amenityPage.getTotalElements(),
                amenityPage.getNumber(),
                amenityPage.getSize(),
                amenityPage.getTotalPages(),
                records
        );
    }

    // Convert Amenity Entity into Response DTO
    private AmenityResponse convertToResponse(Amenity amenity) {

        return new AmenityResponse(
                amenity.getAmenityId(),
                amenity.getName(),
                amenity.getDescription()
        );
    }
}
