package com.hotelmanagement.service;

import com.hotelmanagement.entity.Room;
import com.hotelmanagement.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    // 1. Get all rooms
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    // 2. Get room by ID
    public Room getRoomById(Integer roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));
    }

    // 3. Add new room
    public Room addRoom(Room room) {
        return roomRepository.save(room);
    }

    // 4. Update existing room
    public Room updateRoom(Integer roomId, Room updatedRoom) {
        Room existingRoom = getRoomById(roomId);

        existingRoom.setRoomNumber(updatedRoom.getRoomNumber());
        existingRoom.setRoomTypeId(updatedRoom.getRoomTypeId());
        existingRoom.setIsAvailable(updatedRoom.getIsAvailable());

        return roomRepository.save(existingRoom);
    }

    // 5. Find rooms by room type
    public List<Room> getRoomsByRoomType(Integer roomTypeId) {
        return roomRepository.findByRoomTypeId(roomTypeId);
    }

    // 6. Find rooms by availability
    public List<Room> getRoomsByAvailability(Boolean isAvailable) {
        return roomRepository.findByIsAvailable(isAvailable);
    }

    // 7. Find room by room number
    public Room getRoomByRoomNumber(Integer roomNumber) {
        return roomRepository.findByRoomNumber(roomNumber);
    }
}
