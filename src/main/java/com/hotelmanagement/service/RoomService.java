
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

    // 1. Get all rooms
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    // 2. Get room by ID without displaying ID
    public RoomResponse getRoomById(Integer roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

        return new RoomResponse(
                room.getRoomNumber(),
                room.getRoomTypeId(),
                room.getIsAvailable()
        );
    }

    // 3. Add new room
    public Room addRoom(Room room) {
        return roomRepository.save(room);
    }

    // 4. Update existing room without displaying ID
    public RoomResponse updateRoom(Integer roomId, Room updatedRoom) {

        Room existingRoom = roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

        existingRoom.setRoomNumber(updatedRoom.getRoomNumber());
        existingRoom.setRoomTypeId(updatedRoom.getRoomTypeId());
        existingRoom.setIsAvailable(updatedRoom.getIsAvailable());

        Room savedRoom = roomRepository.save(existingRoom);

        return new RoomResponse(
                savedRoom.getRoomNumber(),
                savedRoom.getRoomTypeId(),
                savedRoom.getIsAvailable()
        );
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

    // 8. Get rooms with pagination without displaying Room ID
    public Page<RoomResponse> getRoomsWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return roomRepository.findAll(pageable)
                .map(room -> new RoomResponse(
                        room.getRoomNumber(),
                        room.getRoomTypeId(),
                        room.getIsAvailable()
                ));
    }

    // 9. Get room details with booking history
    public RoomDetailsResponse getRoomDetails(Integer roomId) {

        RoomResponse room = getRoomById(roomId);

        List<ReservationHistoryResponse> reservations =
                reservationService.getReservationsByRoomId(roomId);

        return new RoomDetailsResponse(room, reservations);
    }
}
