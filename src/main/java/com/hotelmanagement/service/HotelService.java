package com.hotelmanagement.service;

import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.repository.HotelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;

    public Page<Hotel> getAllHotels(
            String keyword,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                size,
                Sort.by("hotelId").ascending()
        );

        if (keyword == null || keyword.trim().isEmpty()) {
            return hotelRepository.findAll(pageable);
        }

        return hotelRepository
                .findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(
                        keyword.trim(),
                        keyword.trim(),
                        pageable
                );
    }
}