package com.hotelmanagement.controller;

import com.hotelmanagement.entity.Room;
import com.hotelmanagement.service.RoomService;
import org.springframework.web.bind.annotation.*;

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
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    // 2. Get room by ID
    @GetMapping("/{roomId}")
    public Room getRoomById(@PathVariable Integer roomId) {
        return roomService.getRoomById(roomId);
    }

    // 3. Add new room
    @PostMapping
    public Room addRoom(@RequestBody Room room) {
        return roomService.addRoom(room);
    }

    // 4. Update room
    @PutMapping("/{roomId}")
    public Room updateRoom(
            @PathVariable Integer roomId,
            @RequestBody Room room) {
        return roomService.updateRoom(roomId, room);
    }

    // 5. Find rooms by room type
    @GetMapping("/type/{roomTypeId}")
    public List<Room> getRoomsByRoomType(
            @PathVariable Integer roomTypeId) {
        return roomService.getRoomsByRoomType(roomTypeId);
    }

    // 6. Find rooms by availability
    @GetMapping("/availability/{isAvailable}")
    public List<Room> getRoomsByAvailability(
            @PathVariable Boolean isAvailable) {
        return roomService.getRoomsByAvailability(isAvailable);
    }

    // 7. Find room by room number
    @GetMapping("/number/{roomNumber}")
    public Room getRoomByRoomNumber(
            @PathVariable Integer roomNumber) {
        return roomService.getRoomByRoomNumber(roomNumber);
    }
}
