package com.hotelmanagement.controller;
import com.hotelmanagement.dto.HotelDetailsResponse;
import com.hotelmanagement.dto.HotelUpdateRequest;
import com.hotelmanagement.dto.HotelRequest;
import com.hotelmanagement.dto.HotelResponse;
import com.hotelmanagement.entity.Hotel;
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

    @GetMapping
    public Page<HotelResponse> getAllHotels(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return hotelService.getAllHotels(keyword, page, size);
    }

    //add hotel
    @PostMapping
    public ResponseEntity<Hotel> addHotel(
            @Valid @RequestBody HotelRequest request) {

        Hotel savedHotel = hotelService.addHotel(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedHotel);
    }

//Update Hotel
@PutMapping("/{hotelId}")
public ResponseEntity<Hotel> updateHotel(
        @PathVariable Integer hotelId,
        @Valid @RequestBody HotelUpdateRequest request) {

    Hotel updatedHotel = hotelService.updateHotel(hotelId, request);

    return ResponseEntity.ok(updatedHotel);
}

//display aminity
    @GetMapping("/{hotelId}")
    public ResponseEntity<HotelDetailsResponse> getHotelDetails(
            @PathVariable Integer hotelId) {

        HotelDetailsResponse response =
                hotelService.getHotelDetails(hotelId);

        return ResponseEntity.ok(response);
    }

    //search hotel by id
    @GetMapping("/search")
    public ResponseEntity<Hotel> searchHotelById(
            @RequestParam("hotelId") Integer hotelId) {

        Hotel hotel = hotelService.searchHotelById(hotelId);

        return ResponseEntity.ok(hotel);
    }
}