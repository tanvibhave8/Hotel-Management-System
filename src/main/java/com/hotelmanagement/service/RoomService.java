
package com.hotelmanagement.service;

import com.hotelmanagement.dto.RoomResponse;
import com.hotelmanagement.dto.RoomDetailsResponse;
import com.hotelmanagement.dto.ReservationHistoryResponse;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ReservationService reservationService;

    public RoomService(
            RoomRepository roomRepository,
            ReservationService reservationService) {
        this.roomRepository = roomRepository;
        this.reservationService = reservationService;
    }

    // Reusable method: converts Room into RoomResponse
    // Room ID is not included in RoomResponse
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
                        new RuntimeException("Room not found"));

        return convertToResponse(room);
    }

    // 3. Add new room
    public RoomResponse addRoom(Room room) {
        Room savedRoom = roomRepository.save(room);
        return convertToResponse(savedRoom);
    }

    // 4. Update existing room
    public RoomResponse updateRoom(
            Integer roomId, Room updatedRoom) {

        Room existingRoom = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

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

    // 7. Find room by room number
    public RoomResponse getRoomByRoomNumber(Integer roomNumber) {
        Room room = roomRepository.findByRoomNumber(roomNumber);

        if (room == null) {
            throw new RuntimeException("Room not found");
        }

        return convertToResponse(room);
    }

    // 8. Get rooms with pagination
    public Page<RoomResponse> getRoomsWithPagination(
            int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return roomRepository.findAll(pageable)
                .map(this::convertToResponse);
    }

    // 9. Get room details with booking history
    public RoomDetailsResponse getRoomDetails(Integer roomId) {

        RoomResponse room = getRoomById(roomId);

        List<ReservationHistoryResponse> reservations =
                reservationService.getReservationsByRoomId(roomId);

        return new RoomDetailsResponse(room, reservations);
    }
}
