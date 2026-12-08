
package com.hotelmanagement.controller;

import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.dto.RoomTypeResponse;
import com.hotelmanagement.service.RoomTypeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-types")
@CrossOrigin(origins = "*")
public class RoomTypeController {

    @Autowired
    private RoomTypeService roomTypeService;

    // Get all room types
    @GetMapping
    public ResponseEntity<List<RoomTypeResponse>> getAllRoomTypes() {

        List<RoomTypeResponse> response =
                roomTypeService.getAllRoomTypes()
                        .stream()
                        .map(roomType -> {
                            RoomTypeResponse dto = new RoomTypeResponse();
//                            dto.setRoomTypeId(roomType.getRoomTypeId());

                            dto.setTypeName(roomType.getTypeName());
                            dto.setDescription(roomType.getDescription());
                            dto.setMaxOccupancy(roomType.getMaxOccupancy());
                            dto.setPricePerNight(roomType.getPricePerNight());

                            return dto;
                        })
                        .toList();

        return ResponseEntity.ok(response);
    }

    // Add room type
    @PostMapping("/add")
    public ResponseEntity<RoomTypeResponse> createRoomType(
            @RequestBody RoomType roomType) {

        RoomType saved = roomTypeService.saveRoomType(roomType);

        RoomTypeResponse dto = new RoomTypeResponse();

        dto.setTypeName(saved.getTypeName());
        dto.setDescription(saved.getDescription());
        dto.setMaxOccupancy(saved.getMaxOccupancy());
        dto.setPricePerNight(saved.getPricePerNight());

        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    // Update room type
    @PutMapping("/{id}")
    public ResponseEntity<RoomTypeResponse> updateRoomType(
            @PathVariable Integer id,
            @RequestBody RoomType roomType) {

        RoomType updated = roomTypeService.updateRoomType(id, roomType);

        RoomTypeResponse dto = new RoomTypeResponse();

        dto.setTypeName(updated.getTypeName());
        dto.setDescription(updated.getDescription());
        dto.setMaxOccupancy(updated.getMaxOccupancy());
        dto.setPricePerNight(updated.getPricePerNight());

        return ResponseEntity.ok(dto);
    }
}
