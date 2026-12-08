
package com.hotelmanagement.controller;

import com.hotelmanagement.dto.ReservationHistoryResponse;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.service.ReservationService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import com.hotelmanagement.dto.*;
import com.hotelmanagement.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.http.*;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // 1. Get all reservations
    @GetMapping
    public Page<Reservation> getAllReservations(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(required=false) String keyword) {
        return reservationService.getPaginatedReservations(page,size,keyword);
    }

    // 2. Get reservation by ID
    @GetMapping("/{reservationId}")
    public Reservation getReservationById(
            @PathVariable Integer reservationId) {
        return reservationService.getReservationById(reservationId);
    }

    // 3. Create reservation
    @PostMapping
    public Reservation createReservation(
            @RequestBody Reservation reservation) {
        return reservationService.createReservation(reservation);
    }

    // 4. Update reservation
    @PutMapping("/{reservationId}")
    public Reservation updateReservation(
            @PathVariable Integer reservationId,
            @RequestBody Reservation reservation) {
        return reservationService.updateReservation(
                reservationId, reservation);
    }

    // 5. Customer booking history
    @GetMapping("/history/{guestEmail}")
    public List<Reservation> getBookingHistory(
            @PathVariable String guestEmail) {
        return reservationService.getReservationsByGuestEmail(guestEmail);
    }

    // 6. Get reservations by room (without displaying roomId)
    @GetMapping("/room/{roomId}")
    public List<ReservationHistoryResponse> getReservationsByRoom(
            @PathVariable Integer roomId) {
        return reservationService.getReservationsByRoomId(roomId);
    }

    // 7. Calculate booking amount
    @GetMapping("/calculate")
    public BigDecimal calculateBookingAmount(
            @RequestParam Integer roomId,
            @RequestParam String checkInDate,
            @RequestParam String checkOutDate) {

        return reservationService.calculateBookingAmount(
                roomId,
                LocalDate.parse(checkInDate),
                LocalDate.parse(checkOutDate));
    }

    // 8. Cancel reservation
    @DeleteMapping("/{reservationId}")
    public String cancelReservation(
            @PathVariable Integer reservationId) {
        reservationService.cancelReservation(reservationId);
        return "Reservation cancelled successfully";
    }
    // OPEN ADD POP-UP / PAGE: Fetches rooms for the dropdown
    @GetMapping("/add-form")
    public ResponseEntity<ReservationFormDTO> getAddForm() {
        return ResponseEntity.ok(reservationService.getAddFormData());
    }

    // SUBMIT ADD POP-UP / PAGE: Saves new reservation
    @PostMapping("/add")
    public ResponseEntity<Reservation> addReservation(@RequestBody ReservationRequestDTO requestDTO) {
        Reservation saved = reservationService.createReservation(requestDTO);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // OPEN EDIT POP-UP / PAGE: Fetches existing reservation + rooms for dropdown
    @GetMapping("/edit-form/{id}")
    public ResponseEntity<ReservationFormDTO> getEditForm(@PathVariable Integer id) {
        return ResponseEntity.ok(reservationService.getEditFormData(id));
    }

    // SUBMIT EDIT POP-UP / PAGE: Updates existing reservation
    @PostMapping("/update/{id}")
    public ResponseEntity<Reservation> updateReservation(
            @PathVariable Integer id,
            @RequestBody ReservationRequestDTO requestDTO) {
        return ResponseEntity.ok(reservationService.updateReservation(id, requestDTO));
    }

    // PAGE 2: Reservation summary + linked Review records
    @GetMapping("/{id}/details")
    public ResponseEntity<ReservationDetailsDTO> getReservationDetails(@PathVariable Integer id) {
        return ResponseEntity.ok(reservationService.getReservationWithReviews(id));
    }

    // PAGE 2 ACTION: Add a new Review for Reservation {id}
    @PostMapping("/{id}/reviews")
    public ResponseEntity<Review> addReview(
            @PathVariable Integer id,
            @RequestBody ReviewRequestDTO requestDTO) {
        Review savedReview = reservationService.addReviewToReservation(id, requestDTO);
        return new ResponseEntity<>(savedReview, HttpStatus.CREATED);
    }

}
