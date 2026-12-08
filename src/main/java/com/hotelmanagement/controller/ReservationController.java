package com.hotelmanagement.controller;

import com.hotelmanagement.dto.ReservationDetailsDTO;
import com.hotelmanagement.dto.ReservationFormDTO;
import com.hotelmanagement.dto.ReservationRequestDTO;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.service.ReservationService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shruti/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public ResponseEntity<Page<Reservation>> getAllReservations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(reservationService.getPaginatedReservations(page, size, keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Integer id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @GetMapping("/add-form")
    public ResponseEntity<ReservationFormDTO> getAddForm() {
        return ResponseEntity.ok(reservationService.getAddFormData());
    }

    @PostMapping("/add")
    public ResponseEntity<Reservation> addReservation(@RequestBody ReservationRequestDTO requestDTO) {
        Reservation saved = reservationService.createReservation(requestDTO);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/edit-form/{id}")
    public ResponseEntity<ReservationFormDTO> getEditForm(@PathVariable Integer id) {
        return ResponseEntity.ok(reservationService.getEditFormData(id));
    }

    @PostMapping("/update/{id}")
    public ResponseEntity<Reservation> updateReservation(
            @PathVariable Integer id,
            @RequestBody ReservationRequestDTO requestDTO) {
        return ResponseEntity.ok(reservationService.updateReservation(id, requestDTO));
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<ReservationDetailsDTO> getReservationWithReviews(@PathVariable Integer id) {
        return ResponseEntity.ok(reservationService.getReservationWithReviews(id));
    }
}