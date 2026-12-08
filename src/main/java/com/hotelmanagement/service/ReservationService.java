
package com.hotelmanagement.service;

import com.hotelmanagement.dto.ReservationHistoryResponse;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.repository.ReservationRepository;
import com.hotelmanagement.repository.RoomRepository;
import com.hotelmanagement.repository.RoomTypeRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            RoomRepository roomRepository,
            RoomTypeRepository roomTypeRepository) {

        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
    }

    // 1. Get all reservations
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    // 2. Get reservation by ID
    public Reservation getReservationById(Integer reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reservation not found"));
    }

    // 3. Get customer booking history
    public List<Reservation> getReservationsByGuestEmail(String guestEmail) {
        return reservationRepository.findByGuestEmail(guestEmail);
    }

    // 4. Get reservations by room ID without displaying Room ID
    public List<ReservationHistoryResponse> getReservationsByRoomId(Integer roomId) {

        List<Reservation> reservations =
                reservationRepository.findByRoomId(roomId);

        return reservations.stream()
                .map(reservation -> new ReservationHistoryResponse(
                        reservation.getReservationId(),
                        reservation.getGuestName(),
                        reservation.getGuestEmail(),
                        reservation.getGuestPhone(),
                        reservation.getCheckInDate(),
                        reservation.getCheckOutDate()
                ))
                .toList();
    }

    // 5. Create a reservation
    public Reservation createReservation(Reservation reservation) {

        // Validate guest details
        if (reservation.getGuestName() == null ||
                reservation.getGuestName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Guest name is required");
        }

        if (reservation.getGuestEmail() == null ||
                reservation.getGuestEmail().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Guest email is required");
        }

        if (reservation.getGuestPhone() == null ||
                reservation.getGuestPhone().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Guest phone is required");
        }

        // Validate dates
        LocalDate checkIn = reservation.getCheckInDate();
        LocalDate checkOut = reservation.getCheckOutDate();

        if (checkIn == null || checkOut == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-in and check-out dates are required");
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-out date must be after check-in date");
        }

        // Check room
        Integer roomId = reservation.getRoomId();

        if (roomId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Room ID is required");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room not found"));

        if (Boolean.FALSE.equals(room.getIsAvailable())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Room is not available");
        }

        // Check overlapping bookings
        List<Reservation> overlappingReservations =
                reservationRepository
                        .findByRoomIdAndCheckInDateLessThanAndCheckOutDateGreaterThan(
                                roomId, checkOut, checkIn);

        if (!overlappingReservations.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Room is already booked for these dates");
        }

        return reservationRepository.save(reservation);
    }

    // 6. Calculate booking amount
    public BigDecimal calculateBookingAmount(
            Integer roomId,
            LocalDate checkInDate,
            LocalDate checkOutDate) {

        if (checkInDate == null || checkOutDate == null ||
                !checkOutDate.isAfter(checkInDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid booking dates");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room not found"));

        RoomType roomType = roomTypeRepository
                .findById(room.getRoomTypeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room type not found"));

        long nights = ChronoUnit.DAYS.between(
                checkInDate, checkOutDate);

        BigDecimal pricePerNight = roomType.getPricePerNight();

        return pricePerNight.multiply(BigDecimal.valueOf(nights));
    }

    // 7. Update reservation
    public Reservation updateReservation(
            Integer reservationId,
            Reservation updatedReservation) {

        Reservation existing = getReservationById(reservationId);

        LocalDate checkIn = updatedReservation.getCheckInDate();
        LocalDate checkOut = updatedReservation.getCheckOutDate();

        if (checkIn == null || checkOut == null ||
                !checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid booking dates");
        }

        Integer roomId = existing.getRoomId();

        List<Reservation> overlappingReservations =
                reservationRepository
                        .findByRoomIdAndCheckInDateLessThanAndCheckOutDateGreaterThan(
                                roomId, checkOut, checkIn);

        boolean conflict = overlappingReservations.stream()
                .anyMatch(r ->
                        !r.getReservationId().equals(reservationId));

        if (conflict) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Room is already booked for these dates");
        }

        existing.setGuestName(updatedReservation.getGuestName());
        existing.setGuestEmail(updatedReservation.getGuestEmail());
        existing.setGuestPhone(updatedReservation.getGuestPhone());
        existing.setCheckInDate(checkIn);
        existing.setCheckOutDate(checkOut);

        return reservationRepository.save(existing);
    }

    // 8. Cancel reservation
    public void cancelReservation(Integer reservationId) {
        Reservation reservation = getReservationById(reservationId);
        reservationRepository.delete(reservation);
    }
}
