package com.hotelmanagement.controller;



import com.hotelmanagement.dto.ReservationDetailsDTO;
import com.hotelmanagement.dto.ReservationFormDTO;
import com.hotelmanagement.dto.ReservationRequestDTO;
import com.hotelmanagement.dto.ReviewRequestDTO;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Review;
import com.hotelmanagement.service.ReservationService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // PAGE 1: Paginated list of reservations
    @GetMapping
    public ResponseEntity<Page<Reservation>> getAllReservations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(reservationService.getPaginatedReservations(page, size, keyword));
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
