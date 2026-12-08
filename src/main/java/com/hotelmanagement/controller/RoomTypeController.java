
package com.hotelmanagement.controller;

import com.hotelmanagement.dto.HotelResponse;
import com.hotelmanagement.dto.RoomTypeResponse;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.service.HotelService;
import com.hotelmanagement.service.RoomTypeService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class RoomTypeController {

    private final RoomTypeService roomTypeService;
    private final HotelService hotelService;

    // ==============================
    // ROOM TYPE APIs
    // ==============================

    // Get all room types
    @GetMapping("/room-types")
    public ResponseEntity<List<RoomTypeResponse>> getAllRoomTypes() {

        List<RoomTypeResponse> response =
                roomTypeService.getAllRoomTypes()
                        .stream()
                        .map(roomType -> {
                            RoomTypeResponse dto = new RoomTypeResponse();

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
    @PostMapping("/room-types/add")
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
    @PutMapping("/room-types/{id}")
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

    // ==============================
    // HOTEL APIs
    // ==============================

    // Get all hotels
    @GetMapping("/hotels")
    public ResponseEntity<List<HotelResponse>> getAllHotels(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                hotelService.getAllHotels(keyword, page, size)
        );
    }
}
