
package com.hotelmanagement.controller;

import com.hotelmanagement.dto.RoomRequest;
import com.hotelmanagement.dto.RoomResponse;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.service.RoomService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // 1. Get all rooms with pagination
    @GetMapping
    public Page<RoomResponse> getAllRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return roomService.getAllRooms(page, size);
    }

    // 2. Search rooms by room number
    @GetMapping("/number/{roomNumber}")
    public Page<RoomResponse> getRoomsByRoomNumber(
            @PathVariable Integer roomNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return roomService.getRoomsByRoomNumber(
                roomNumber, page, size);
    }

    // 3. Filter rooms by room type
    @GetMapping("/type/{roomTypeId}")
    public Page<RoomResponse> getRoomsByRoomType(
            @PathVariable Integer roomTypeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return roomService.getRoomsByRoomType(
                roomTypeId, page, size);
    }

    // 4. Filter rooms by availability
    @GetMapping("/availability/{isAvailable}")
    public Page<RoomResponse> getRoomsByAvailability(
            @PathVariable Boolean isAvailable,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return roomService.getRoomsByAvailability(
                isAvailable, page, size);
    }

    // 5. Filter by room type and availability together
    @GetMapping("/filter")
    public Page<RoomResponse> getRoomsByFilters(
            @RequestParam Integer roomTypeId,
            @RequestParam Boolean isAvailable,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return roomService.getRoomsByRoomTypeAndAvailability(
                roomTypeId, isAvailable, page, size);
    }

    // 6. Add new room
    @PostMapping
    public RoomResponse addRoom(
            @RequestBody RoomRequest request) {

        Room room = new Room();
        room.setRoomNumber(request.getRoomNumber());
        room.setRoomTypeId(request.getRoomTypeId());
        room.setIsAvailable(request.getIsAvailable());

        return roomService.addRoom(room);
    }

    // 7. Update existing room
    @PutMapping("/{roomId}")
    public RoomResponse updateRoom(
            @PathVariable Integer roomId,
            @RequestBody RoomRequest request) {

        Room room = new Room();
        room.setRoomNumber(request.getRoomNumber());
        room.setRoomTypeId(request.getRoomTypeId());
        room.setIsAvailable(request.getIsAvailable());

        return roomService.updateRoom(roomId, room);
    }
}
