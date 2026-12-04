package com.hotelmanagement.service;

import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.repository.HotelRepository;
import com.hotelmanagement.repository.RoomTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class RoomTypeService {

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Transactional(readOnly = true)
    public List<RoomType> getAllRoomTypes() {
        return roomTypeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public RoomType getRoomTypeById(Integer id) {
        return roomTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("RoomType not found with id: " + id));
    }

    @Transactional
    public RoomType saveRoomType(RoomType roomType) {
        return roomTypeRepository.save(roomType);
    }

    @Transactional
    public RoomType updateRoomType(Integer id, RoomType updatedDetails) {
        RoomType existing = getRoomTypeById(id);
        existing.setTypeName(updatedDetails.getTypeName());
        existing.setDescription(updatedDetails.getDescription());
        existing.setMaxOccupancy(updatedDetails.getMaxOccupancy());
        existing.setPricePerNight(updatedDetails.getPricePerNight());
        return roomTypeRepository.save(existing);
    }

    @Transactional
    public RoomType addHotelToRoomType(Integer roomTypeId, Integer hotelId) {
        RoomType roomType = getRoomTypeById(roomTypeId);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new RuntimeException("Hotel not found: " + hotelId));

        if (!roomType.getHotels().contains(hotel)) {
            roomType.getHotels().add(hotel);
        }
        if (!hotel.getRoomTypes().contains(roomType)) {
            hotel.getRoomTypes().add(roomType);
        }

        hotelRepository.save(hotel);
        return roomTypeRepository.save(roomType);
    }

    @Transactional(readOnly = true)
    public Set<Hotel> getHotelsByRoomTypeId(Integer id) {
        RoomType roomType = getRoomTypeById(id);
        Set<Hotel> hotels = roomType.getHotels();
        hotels.size();
        return hotels;
    }
}