
package com.hotelmanagement.controller;

import com.hotelmanagement.dto.RoomResponse;
import com.hotelmanagement.dto.RoomDetailsResponse;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.service.RoomService;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // 1. Get all rooms
    @GetMapping
    public List<RoomResponse> getAllRooms() {
        return roomService.getAllRooms();
    }

    // 2. Search room by ID
    @GetMapping("/{roomId}")
    public RoomResponse getRoomById(
            @PathVariable Integer roomId) {
        return roomService.getRoomById(roomId);
    }

    // 3. Add new room
    @PostMapping
    public RoomResponse addRoom(@RequestBody Room room) {
        return roomService.addRoom(room);
    }

    // 4. Update room
    @PutMapping("/{roomId}")
    public RoomResponse updateRoom(
            @PathVariable Integer roomId,
            @RequestBody Room room) {
        return roomService.updateRoom(roomId, room);
    }

    // 5. Find rooms by room type
    @GetMapping("/type/{roomTypeId}")
    public List<RoomResponse> getRoomsByRoomType(
            @PathVariable Integer roomTypeId) {
        return roomService.getRoomsByRoomType(roomTypeId);
    }

    // 6. Find rooms by availability
    @GetMapping("/availability/{isAvailable}")
    public List<RoomResponse> getRoomsByAvailability(
            @PathVariable Boolean isAvailable) {
        return roomService.getRoomsByAvailability(isAvailable);
    }

    // 7. Find room by room number
    @GetMapping("/number/{roomNumber}")
    public RoomResponse getRoomByRoomNumber(
            @PathVariable Integer roomNumber) {
        return roomService.getRoomByRoomNumber(roomNumber);
    }

    // 8. Get rooms with pagination
    @GetMapping("/page")
    public Page<RoomResponse> getRoomsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return roomService.getRoomsWithPagination(page, size);
    }

    // 9. Get room details with booking history
    @GetMapping("/details/{roomId}")
    public RoomDetailsResponse getRoomDetails(
            @PathVariable Integer roomId) {
        return roomService.getRoomDetails(roomId);
    }
}
