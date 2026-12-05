
package com.hotelmanagement.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hotelmanagement.dto.AmenityPageResponse;
import com.hotelmanagement.dto.AmenityRequest;
import com.hotelmanagement.dto.AmenityResponse;
import com.hotelmanagement.dto.HotelResponse;

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.entity.HotelAmenity;

import com.hotelmanagement.repository.AmenityRepository;
import com.hotelmanagement.repository.HotelAmenityRepository;

@Service
public class AmenityService {

    private final AmenityRepository amenityRepository;
    private final HotelAmenityRepository hotelAmenityRepository;

    public AmenityService(
            AmenityRepository amenityRepository,
            HotelAmenityRepository hotelAmenityRepository) {

        this.amenityRepository = amenityRepository;
        this.hotelAmenityRepository = hotelAmenityRepository;
    }

    // PAGE 1: Get all amenities with search and pagination
    public Page<Amenity> getAmenities(
            String search, int page, int size) {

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

        return new AmenityResponse(
                updatedAmenity.getAmenityId(),
                updatedAmenity.getName(),
                updatedAmenity.getDescription()
        );
    }

    // PAGE 3: Get updated amenities with pagination and search
    public AmenityPageResponse getUpdatedAmenities(
            String search, int page, int size) {

        Page<Amenity> amenityPage =
                getAmenities(search, page, size);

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

    // PAGE 4: Get hotels associated with a particular amenity
    @Transactional(readOnly = true)
    public List<HotelResponse> getHotelsByAmenityId(
            Integer amenityId) {

        // Check whether the amenity exists
        if (!amenityRepository.existsById(amenityId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Amenity not found with ID: " + amenityId
            );
        }

        // Fetch associated HotelAmenity records
        List<HotelAmenity> hotelAmenities =
                hotelAmenityRepository
                        .findByAmenity_AmenityId(amenityId);

        // Convert associated hotels into DTOs
        return hotelAmenities.stream()
                .map(hotelAmenity -> {
                    Hotel hotel = hotelAmenity.getHotel();

                    return new HotelResponse(
                            hotel.getHotelId(),
                            hotel.getName(),
                            hotel.getLocation(),
                            hotel.getDescription()
                    );
                })
                .collect(Collectors.toList());
    }

}
