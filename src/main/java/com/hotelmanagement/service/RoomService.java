
package com.hotelmanagement.service;

import com.hotelmanagement.dto.RoomResponse;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.repository.RoomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    // Convert Room entity to response without roomId
    private RoomResponse convertToResponse(Room room) {
        return new RoomResponse(
                room.getRoomNumber(),
                room.getRoomTypeId(),
                room.getIsAvailable()
        );
    }

    // 1. Get all rooms
    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // 2. Get room by ID
    public RoomResponse getRoomById(Integer roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Room not found"
                        ));

        return convertToResponse(room);
    }

    // 3. Add new room
    public RoomResponse addRoom(Room room) {
        room.setRoomId(null);
        Room savedRoom = roomRepository.save(room);
        return convertToResponse(savedRoom);
    }

    // 4. Update existing room
    public RoomResponse updateRoom(Integer roomId, Room updatedRoom) {
        Room existingRoom = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Room not found"
                        ));

        existingRoom.setRoomNumber(updatedRoom.getRoomNumber());
        existingRoom.setRoomTypeId(updatedRoom.getRoomTypeId());
        existingRoom.setIsAvailable(updatedRoom.getIsAvailable());

        Room savedRoom = roomRepository.save(existingRoom);
        return convertToResponse(savedRoom);
    }

    // 5. Find rooms by room type
    public List<RoomResponse> getRoomsByRoomType(Integer roomTypeId) {
        return roomRepository.findByRoomTypeId(roomTypeId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // 6. Find rooms by availability
    public List<RoomResponse> getRoomsByAvailability(Boolean isAvailable) {
        return roomRepository.findByIsAvailable(isAvailable)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // 7. Find rooms by room number
    public List<RoomResponse> getRoomByRoomNumber(Integer roomNumber) {
        return roomRepository.findAllByRoomNumber(roomNumber)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // 8. Get rooms with pagination
    public Page<RoomResponse> getRoomsWithPagination(int page, int size) {
        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 0 or greater and size must be greater than 0"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        return roomRepository.findAll(pageable)
                .map(this::convertToResponse);
    }
}
