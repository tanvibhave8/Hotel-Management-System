
package com.hotelmanagement.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hotelmanagement.dto.RoomTypeRequest;
import com.hotelmanagement.dto.RoomTypeResponse;
import com.hotelmanagement.service.RoomTypeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/room-types")
@CrossOrigin(origins = "*")
public class RoomTypeController {

    private final RoomTypeService roomTypeService;

    public RoomTypeController(RoomTypeService roomTypeService) {
        this.roomTypeService = roomTypeService;
    }

    // GET: Search and Pagination
    @GetMapping
    public ResponseEntity<?> getAllRoomTypes(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        var roomTypePage =
                roomTypeService.getAllRoomTypes(search, page, size);

        var records = roomTypePage.getContent()
                .stream()
                .map(roomType -> new RoomTypeResponse(
                        roomType.getTypeName(),
                        roomType.getDescription(),
                        roomType.getMaxOccupancy(),
                        roomType.getPricePerNight()
                ))
                .toList();

        return ResponseEntity.ok(records);
    }

    // POST: Add RoomType
    @PostMapping
    public ResponseEntity<RoomTypeResponse> createRoomType(
            @Valid @RequestBody RoomTypeRequest request) {

        var roomType = new com.hotelmanagement.entity.RoomType();

        roomType.setTypeName(request.getTypeName());
        roomType.setDescription(request.getDescription());
        roomType.setMaxOccupancy(request.getMaxOccupancy());
        roomType.setPricePerNight(request.getPricePerNight());

        var saved = roomTypeService.saveRoomType(roomType);

        RoomTypeResponse response = new RoomTypeResponse(
                saved.getTypeName(),
                saved.getDescription(),
                saved.getMaxOccupancy(),
                saved.getPricePerNight()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT: Update RoomType
    @PutMapping("/{id}")
    public ResponseEntity<RoomTypeResponse> updateRoomType(
            @PathVariable Integer id,
            @Valid @RequestBody RoomTypeRequest request) {

        var roomType = new com.hotelmanagement.entity.RoomType();

        roomType.setTypeName(request.getTypeName());
        roomType.setDescription(request.getDescription());
        roomType.setMaxOccupancy(request.getMaxOccupancy());
        roomType.setPricePerNight(request.getPricePerNight());

        var updated = roomTypeService.updateRoomType(id, roomType);

        RoomTypeResponse response = new RoomTypeResponse(
                updated.getTypeName(),
                updated.getDescription(),
                updated.getMaxOccupancy(),
                updated.getPricePerNight()
        );

        return ResponseEntity.ok(response);
    }
}

