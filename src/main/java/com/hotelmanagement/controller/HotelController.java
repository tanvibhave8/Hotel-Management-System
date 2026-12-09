
package com.hotelmanagement.controller;

import com.hotelmanagement.dto.HotelRequest;
import com.hotelmanagement.dto.HotelResponse;
import com.hotelmanagement.dto.HotelUpdateRequest;
import com.hotelmanagement.service.HotelService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    // 1. Display all hotels with pagination and search
    @GetMapping
    public Page<HotelResponse> getAllHotels(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return hotelService.getAllHotels(keyword, page, size);
    }

    // 2. Add hotel
    @PostMapping
    public ResponseEntity<HotelResponse> addHotel(
            @Valid @RequestBody HotelRequest request) {

        HotelResponse savedHotel = hotelService.addHotel(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedHotel);
    }

    // 3. Update hotel
    @PutMapping("/{hotelId}")
    public ResponseEntity<HotelResponse> updateHotel(
            @PathVariable Integer hotelId,
            @Valid @RequestBody HotelUpdateRequest request) {

        HotelResponse updatedHotel =
                hotelService.updateHotel(hotelId, request);

        return ResponseEntity.ok(updatedHotel);
    }

    // 4. Search hotel by ID
    @GetMapping("/search")
    public ResponseEntity<HotelResponse> searchHotelById(
            @RequestParam Integer hotelId) {

        HotelResponse hotel =
                hotelService.searchHotelById(hotelId);

        return ResponseEntity.ok(hotel);
    }
}
