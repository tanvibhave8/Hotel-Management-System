package com.hotelmanagement.service;

import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.dto.HotelResponse;
import com.hotelmanagement.repository.HotelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;

    public Page<HotelResponse> getAllHotels(
            String keyword, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Hotel> hotels;

        if (keyword == null || keyword.isEmpty()) {

            hotels = hotelRepository.findAll(pageable);

        } else {

            hotels = hotelRepository
                    .findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(
                            keyword, keyword, pageable);
        }

        return hotels.map(hotel -> new HotelResponse(
                hotel.getName(),
                hotel.getLocation(),
                hotel.getDescription()
        ));
    }
}