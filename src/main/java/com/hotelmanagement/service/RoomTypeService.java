
package com.hotelmanagement.service;

import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.repository.RoomTypeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomTypeService {

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    @Transactional(readOnly = true)
    public List<RoomType> getAllRoomTypes() {
        return roomTypeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public RoomType getRoomTypeById(Integer id) {
        return roomTypeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("RoomType not found with id: " + id));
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
    public void deleteRoomType(Integer id) {
        RoomType existing = getRoomTypeById(id);
        roomTypeRepository.delete(existing);
    }
}
