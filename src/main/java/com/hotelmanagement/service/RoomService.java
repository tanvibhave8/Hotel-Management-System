
package com.hotelmanagement.service;

import com.hotelmanagement.dto.RoomResponse;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.repository.RoomRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    private static final List<Integer> ALLOWED_PAGE_SIZES =
            List.of(5, 10, 20, 50);

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    private RoomResponse convertToResponse(Room room) {
        return new RoomResponse(
                room.getRoomNumber(),
                room.getRoomTypeId(),
                room.getIsAvailable()
        );
    }

    // 1. Get all rooms with pagination
    @Transactional(readOnly = true)
    public Page<RoomResponse> getAllRooms(int page, int size) {

        Pageable pageable = createPageable(page, size);

        return roomRepository.findAll(pageable)
                .map(this::convertToResponse);
    }

    // 2. Add room
    @Transactional
    public RoomResponse addRoom(Room room) {

        room.setRoomId(null);

        Room savedRoom = roomRepository.save(room);

        return convertToResponse(savedRoom);
    }

    // 3. Update room
    @Transactional
    public RoomResponse updateRoom(
            Integer roomId, Room updatedRoom) {

        Room existingRoom = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Room not found"
                        )
                );

        existingRoom.setRoomNumber(updatedRoom.getRoomNumber());
        existingRoom.setRoomTypeId(updatedRoom.getRoomTypeId());
        existingRoom.setIsAvailable(updatedRoom.getIsAvailable());

        Room savedRoom = roomRepository.save(existingRoom);

        return convertToResponse(savedRoom);
    }

    // 4. Search by room number
    @Transactional(readOnly = true)
    public Page<RoomResponse> getRoomsByRoomNumber(
            Integer roomNumber, int page, int size) {

        Pageable pageable = createPageable(page, size);

        return roomRepository.findByRoomNumber(roomNumber, pageable)
                .map(this::convertToResponse);
    }

    // 5. Filter by room type
    @Transactional(readOnly = true)
    public Page<RoomResponse> getRoomsByRoomType(
            Integer roomTypeId, int page, int size) {

        Pageable pageable = createPageable(page, size);

        return roomRepository.findByRoomTypeId(roomTypeId, pageable)
                .map(this::convertToResponse);
    }

    // 6. Filter by availability
    @Transactional(readOnly = true)
    public Page<RoomResponse> getRoomsByAvailability(
            Boolean isAvailable, int page, int size) {

        Pageable pageable = createPageable(page, size);

        return roomRepository.findByIsAvailable(isAvailable, pageable)
                .map(this::convertToResponse);
    }

    // 7. Filter by room type and availability
    @Transactional(readOnly = true)
    public Page<RoomResponse> getRoomsByRoomTypeAndAvailability(
            Integer roomTypeId,
            Boolean isAvailable,
            int page,
            int size) {

        Pageable pageable = createPageable(page, size);

        return roomRepository.findByRoomTypeIdAndIsAvailable(
                roomTypeId, isAvailable, pageable
        ).map(this::convertToResponse);
    }

    // Common pagination validation
    private Pageable createPageable(int page, int size) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (!ALLOWED_PAGE_SIZES.contains(size)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be 5, 10, 20 or 50"
            );
        }

        return PageRequest.of(
                page,
                size,
                Sort.by("roomId").ascending()
        );
    }
}
