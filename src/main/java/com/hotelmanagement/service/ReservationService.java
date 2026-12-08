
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
import com.hotelmanagement.dto.*;
import com.hotelmanagement.entity.Review;
import com.hotelmanagement.repository.ReviewRepository;
import org.springframework.data.domain.*;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final ReviewRepository reviewRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            RoomRepository roomRepository,
            RoomTypeRepository roomTypeRepository, ReviewRepository reviewRepository) {

        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.reviewRepository = reviewRepository;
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

        Integer roomId = updatedReservation.getRoomId() == null ? existing.getRoomId() : updatedReservation.getRoomId();
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Room not found"));
        if (!roomId.equals(existing.getRoomId()) && !Boolean.TRUE.equals(room.getIsAvailable())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Room unavailable");
        existing.setRoomId(roomId);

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
        if (!reviewRepository.findByReservation_ReservationId(reservationId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation has linked reviews");
        }
        reservationRepository.delete(reservation);
    }
    public Page<Reservation> getPaginatedReservations(int page,int size,String keyword) {
        PageRequest pageable = PageRequest.of(Math.max(0,page),Math.max(1,Math.min(100,size)),Sort.by("reservationId"));
        return keyword == null || keyword.isBlank() ? reservationRepository.findAll(pageable) : reservationRepository.findByGuestNameContainingIgnoreCaseOrGuestEmailContainingIgnoreCase(keyword,keyword,pageable);
    }
    private Reservation fromDto(ReservationRequestDTO dto) {
        Reservation r = new Reservation();
        r.setGuestName(dto.getGuestName()); r.setGuestEmail(dto.getGuestEmail()); r.setGuestPhone(dto.getGuestPhone());
        r.setCheckInDate(dto.getCheckInDate()); r.setCheckOutDate(dto.getCheckOutDate()); r.setRoomId(dto.getRoomId()); return r;
    }
    public Reservation createReservation(ReservationRequestDTO dto) { return createReservation(fromDto(dto)); }
    public Reservation updateReservation(Integer id,ReservationRequestDTO dto) { return updateReservation(id,fromDto(dto)); }
    // 4. Fetch reservation + linked reviews for Page 2
    public ReservationDetailsDTO getReservationWithReviews(Integer id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + id));
        List<Review> reviews = reviewRepository.findByReservation_ReservationId(id);

        return new ReservationDetailsDTO(reservation, reviews);
    }

    // Loads Room list when opening the "Add New" pop-up/page
    public ReservationFormDTO getAddFormData() {
        List<Room> rooms = roomRepository.findAll();
        return new ReservationFormDTO(null, rooms);
    }

    // Loads existing Reservation + Room list when opening the "Edit" pop-up/page
    public ReservationFormDTO getEditFormData(Integer id) {
        Reservation existing = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + id));
        List<Room> rooms = roomRepository.findAll();
        return new ReservationFormDTO(existing, rooms);
    }

    // 5. Add a new Review for a specific Reservation
    public Review addReviewToReservation(Integer reservationId, ReviewRequestDTO dto) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + reservationId));

        if (dto.getRating() == null || dto.getRating() < 1 || dto.getRating() > 5) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
        Review review = new Review();
        review.setReservation(reservation);
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        review.setReviewDate(dto.getReviewDate() != null ? dto.getReviewDate() : java.time.LocalDate.now());

        return reviewRepository.save(review);
    }

}
