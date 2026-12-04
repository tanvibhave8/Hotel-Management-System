package com.hotelmanagement.controller;

import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.service.RoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/room-types")
@CrossOrigin(origins = "*")
public class RoomTypeController {

    @Autowired
    private RoomTypeService roomTypeService;

    @GetMapping
    public ResponseEntity<List<RoomType>> getAllRoomTypes() {
        return ResponseEntity.ok(roomTypeService.getAllRoomTypes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomType> getRoomTypeById(@PathVariable Integer id) {
        return ResponseEntity.ok(roomTypeService.getRoomTypeById(id));
    }

    @PostMapping
    public ResponseEntity<RoomType> createRoomType(@RequestBody RoomType roomType) {
        RoomType saved = roomTypeService.saveRoomType(roomType);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomType> updateRoomType(
            @PathVariable Integer id,
            @RequestBody RoomType roomType) {
        RoomType updated = roomTypeService.updateRoomType(id, roomType);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{roomTypeId}/hotels/{hotelId}")
    public ResponseEntity<RoomType> addHotelToRoomType(
            @PathVariable Integer roomTypeId,
            @PathVariable Integer hotelId) {
        RoomType updated = roomTypeService.addHotelToRoomType(roomTypeId, hotelId);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}/hotels")
    public ResponseEntity<Set<Hotel>> getHotelsByRoomTypeId(@PathVariable Integer id) {
        return ResponseEntity.ok(roomTypeService.getHotelsByRoomTypeId(id));
    }
}