package com.hotelmanagement.service;

import com.hotelmanagement.dto.*;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.entity.HotelAmenity;

import com.hotelmanagement.repository.HotelRepository;
import com.hotelmanagement.repository.HotelAmenityRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final HotelAmenityRepository hotelAmenityRepository;

    // 1. Display hotels with pagination
    public Page<HotelResponse> getAllHotels(int page, int size, String keyword) {

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.max(1, Math.min(size, 100)),
                Sort.by("hotelId").ascending()
        );

        return (keyword == null || keyword.isBlank() ? hotelRepository.findAll(pageable) : hotelRepository.findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(keyword,keyword,pageable))
                .map(this::convertToHotelResponse);
    }

    // 2. Search hotel by name
    public List<HotelResponse> searchByName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Hotel name is required");
        }

        return hotelRepository
                .findByNameContainingIgnoreCase(name.trim())
                .stream()
                .map(this::convertToHotelResponse)
                .toList();
    }

    // 3. Search hotel by location
    public List<HotelResponse> searchByLocation(String location) {

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }

        return hotelRepository
                .findByLocationContainingIgnoreCase(location.trim())
                .stream()
                .map(this::convertToHotelResponse)
                .toList();
    }

    // 4. Search hotel by ID
    public HotelResponse searchById(Integer hotelId) {

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Hotel not found with ID: " + hotelId
                        ));

        return convertToHotelResponse(hotel);
    }

    // 5. Add hotel
    public Hotel addHotel(HotelRequest request) {

        Hotel hotel = new Hotel();

        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setDescription(request.getDescription());

        return hotelRepository.save(hotel);
    }

    // 6. Update hotel
    public Hotel updateHotel(Integer hotelId, HotelRequest request) {

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Hotel not found"
                        ));

        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setDescription(request.getDescription());

        return hotelRepository.save(hotel);
    }

    // 7. Display hotel details and amenities
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public HotelDetailsResponse getHotelDetails(Integer hotelId) {

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Hotel not found"
                        ));

        List<HotelAmenity> hotelAmenities =
                hotelAmenityRepository.findByHotel_HotelId(hotelId);

        List<AmenityResponse> amenities = hotelAmenities.stream()
                .map(ha -> new AmenityResponse(
                        ha.getAmenity().getAmenityId(),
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

    // Convert entity into list response
    private HotelResponse convertToHotelResponse(Hotel hotel) {

        return new HotelResponse(
                hotel.getHotelId(),
                hotel.getName(),
                hotel.getLocation(),
                hotel.getDescription()
        );
    }
}