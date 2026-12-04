package com.hotelmanagement.controller;

import com.hotelmanagement.dto.HotelResponse;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.service.HotelService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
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
}