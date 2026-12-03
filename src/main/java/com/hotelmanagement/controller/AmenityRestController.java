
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
}
