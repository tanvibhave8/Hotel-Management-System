
package com.hotelmanagement.service;

import com.hotelmanagement.dto.HotelRequest;
import com.hotelmanagement.dto.HotelResponse;
import com.hotelmanagement.dto.HotelUpdateRequest;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.repository.HotelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;

    // 1. Display all hotels with pagination and search
    public Page<HotelResponse> getAllHotels(
            String keyword, int page, int size) {

        if (page < 0) {
            page = 0;
        }

        if (size <= 0) {
            size = 10;
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("hotelId").ascending()
        );

        Page<Hotel> hotels;

        if (keyword == null || keyword.trim().isEmpty()) {

            hotels = hotelRepository.findAll(pageable);

        } else {

            hotels = hotelRepository
                    .findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(
                            keyword.trim(),
                            keyword.trim(),
                            pageable
                    );
        }

        return hotels.map(hotel -> new HotelResponse(
                hotel.getName(),
                hotel.getLocation(),
                hotel.getDescription()
        ));
    }

    // 2. Add hotel
    public HotelResponse addHotel(HotelRequest request) {

        Hotel hotel = new Hotel();

        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setDescription(request.getDescription());

        Hotel savedHotel = hotelRepository.save(hotel);

        return convertToResponse(savedHotel);
    }

    // 3. Update hotel
    public HotelResponse updateHotel(
            Integer hotelId,
            HotelUpdateRequest request) {

        Hotel hotel = hotelRepository.findByHotelId(hotelId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Hotel not found with ID: " + hotelId
                        )
                );

        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setDescription(request.getDescription());

        Hotel updatedHotel = hotelRepository.save(hotel);

        return convertToResponse(updatedHotel);
    }

    // 4. Search hotel by ID
    public HotelResponse searchHotelById(Integer hotelId) {

        Hotel hotel = hotelRepository.findByHotelId(hotelId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Hotel not found with ID: " + hotelId
                        )
                );

        return convertToResponse(hotel);
    }

    // Convert Hotel entity to HotelResponse
    private HotelResponse convertToResponse(Hotel hotel) {

        return new HotelResponse(
                hotel.getName(),
                hotel.getLocation(),
                hotel.getDescription()
        );
    }
}
