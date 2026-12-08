
package com.hotelmanagement.controller;

import com.hotelmanagement.dto.ReservationHistoryResponse;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.service.ReservationService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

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
    public List<Reservation> getAllReservations() {
        return reservationService.getAllReservations();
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
}
