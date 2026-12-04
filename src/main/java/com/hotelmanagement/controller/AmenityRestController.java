
package com.hotelmanagement.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotelmanagement.dto.AmenityRequest;
import com.hotelmanagement.dto.AmenityResponse;
import com.hotelmanagement.service.AmenityService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestParam;
import com.hotelmanagement.dto.AmenityPageResponse;

@RestController
@RequestMapping("/api/amenities")
public class AmenityRestController {

    private final AmenityService amenityService;

    public AmenityRestController(AmenityService amenityService) {
        this.amenityService = amenityService;
    }

    // Add a new amenity
    @PostMapping
    public ResponseEntity<AmenityResponse> addAmenity(
            @Valid @RequestBody AmenityRequest request) {

        AmenityResponse response = amenityService.addAmenity(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // Get amenity details for editing
    @GetMapping("/{id}")
    public ResponseEntity<AmenityResponse> getAmenityById(
            @PathVariable Integer id) {

        AmenityResponse response = amenityService.getAmenityById(id);

        return ResponseEntity.ok(response);
    }

    // Update existing amenity
    @PutMapping("/{id}")
    public ResponseEntity<AmenityResponse> updateAmenity(
            @PathVariable Integer id,
            @Valid @RequestBody AmenityRequest request) {

        AmenityResponse response =
                amenityService.updateAmenity(id, request);

        return ResponseEntity.ok(response);
    }


    // Get latest amenity records for Page 3
    @GetMapping("/updated")
    public ResponseEntity<AmenityPageResponse> getUpdatedAmenities(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0) {
            page = 0;
        }

        if (size != 5 && size != 10 && size != 20 && size != 50) {
            size = 10;
        }

        AmenityPageResponse response =
                amenityService.getUpdatedAmenities(search, page, size);

        if (response.getTotalPages() > 0
                && page >= response.getTotalPages()) {

            page = response.getTotalPages() - 1;

            response = amenityService.getUpdatedAmenities(
                    search, page, size
            );
        }

        return ResponseEntity.ok(response);
    }


}
