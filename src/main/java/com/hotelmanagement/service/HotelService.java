package com.hotelmanagement.service;


import com.hotelmanagement.dto.*;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.entity.HotelAmenity;
import com.hotelmanagement.repository.HotelAmenityRepository;
import com.hotelmanagement.repository.HotelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final HotelAmenityRepository hotelAmenityRepository;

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

//add hotel
    public Hotel addHotel(HotelRequest request) {

        Hotel hotel = new Hotel();

        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setDescription(request.getDescription());

        return hotelRepository.save(hotel);
    }

//update hotel
    public Hotel updateHotel(Integer hotelId, HotelUpdateRequest request) {

        // Find existing hotel
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() ->
                        new RuntimeException("Hotel not found with ID: " + hotelId));

        // Update hotel details
        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setDescription(request.getDescription());

        // Save updated hotel
        return hotelRepository.save(hotel);
    }

//Display 2nd page
public HotelDetailsResponse getHotelDetails(Integer hotelId) {

    Hotel hotel = hotelRepository.findById(hotelId)
            .orElseThrow(() ->
                    new RuntimeException("Hotel not found"));

    List<HotelAmenity> hotelAmenities =
            hotelAmenityRepository.findByHotelId(hotelId);

    List<AmenityResponse> amenities = hotelAmenities.stream()
            .map(ha -> new AmenityResponse(
                    ha.getAmenity().getName(),
                    ha.getAmenity().getDescription()
            ))
            .toList();

    return new HotelDetailsResponse(
            hotel.getName(),
            hotel.getLocation(),
            hotel.getDescription(),
            amenities
    );
}

//seach by hotelid
    public Hotel searchHotelById(Integer hotelId) {

        return hotelRepository.findById(hotelId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Hotel not found with ID: " + hotelId
                        ));
    }

}