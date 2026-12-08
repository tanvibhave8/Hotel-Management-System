package com.hotelmanagement.controller;

import com.hotelmanagement.dto.*;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.service.HotelService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    // 1. Hotel list with pagination
    @GetMapping
    public Page<HotelResponse> getAllHotels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size, @RequestParam(required=false) String keyword) {

        return hotelService.getAllHotels(page, size, keyword);
    }

    // 2. Search hotel by ID
    @GetMapping("/search/id/{hotelId}")
    public ResponseEntity<HotelResponse> searchById(
            @PathVariable Integer hotelId) {

        return ResponseEntity.ok(
                hotelService.searchById(hotelId)
        );
    }

    // 3. Search hotel by name
    @GetMapping("/search/name")
    public ResponseEntity<List<HotelResponse>> searchByName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                hotelService.searchByName(name)
        );
    }

    // 4. Search hotel by location
    @GetMapping("/search/location")
    public ResponseEntity<List<HotelResponse>> searchByLocation(
            @RequestParam String location) {

        return ResponseEntity.ok(
                hotelService.searchByLocation(location)
        );
    }

    // 5. Add hotel
    @PostMapping
    public ResponseEntity<Hotel> addHotel(
            @Valid @RequestBody HotelRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(hotelService.addHotel(request));
    }

    // 6. Update hotel
    @PutMapping("/{hotelId}")
    public ResponseEntity<Hotel> updateHotel(
            @PathVariable Integer hotelId,
            @Valid @RequestBody HotelRequest request) {

        return ResponseEntity.ok(
                hotelService.updateHotel(hotelId, request)
        );
    }

    // 7. View hotel details and amenities
    @GetMapping("/{hotelId}")
    public ResponseEntity<HotelDetailsResponse> getHotelDetails(
            @PathVariable Integer hotelId) {

        return ResponseEntity.ok(
                hotelService.getHotelDetails(hotelId)
        );
    }
}