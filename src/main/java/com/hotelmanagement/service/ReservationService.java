package com.hotelmanagement.service;

import com.hotelmanagement.dto.ReservationDetailsDTO;
import com.hotelmanagement.dto.ReservationFormDTO;
import com.hotelmanagement.dto.ReservationRequestDTO;
import com.hotelmanagement.dto.ReviewRequestDTO;
import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Review;
import com.hotelmanagement.entity.Room;
import com.hotelmanagement.repository.ReservationRepository;
import com.hotelmanagement.repository.ReviewRepository;
import com.hotelmanagement.repository.RoomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepo;
    private final RoomRepository roomRepo;
    private final ReviewRepository reviewRepo;

    public ReservationService(ReservationRepository reservationRepo,
                              RoomRepository roomRepo,
                              ReviewRepository reviewRepo) {
        this.reservationRepo = reservationRepo;
        this.roomRepo = roomRepo;
        this.reviewRepo = reviewRepo;
    }

    // 1. Paginated list for Page 1
    public Page<Reservation> getPaginatedReservations(int page, int size, String keyword) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("reservationId").ascending());
        if (keyword != null && !keyword.trim().isEmpty()) {
            return reservationRepo.findByGuestNameContainingIgnoreCaseOrGuestEmailContainingIgnoreCase(
                    keyword.trim(), keyword.trim(), pageable);
        }
        return reservationRepo.findAll(pageable);
    }

    public Reservation getReservationById(Integer id) {
        return reservationRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }

    // 2. Add a new reservation
    public Reservation createReservation(ReservationRequestDTO dto) {
        Room room = roomRepo.findById(dto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found with ID: " + dto.getRoomId()));

        Reservation reservation = new Reservation();
        reservation.setGuestName(dto.getGuestName());
        reservation.setGuestEmail(dto.getGuestEmail());
        reservation.setGuestPhone(dto.getGuestPhone());
        reservation.setCheckInDate(dto.getCheckInDate());
        reservation.setCheckOutDate(dto.getCheckOutDate());
        reservation.setRoom(room);

        return reservationRepo.save(reservation);
    }

    // 3. Update an existing reservation
    public Reservation updateReservation(Integer id, ReservationRequestDTO dto) {
        Reservation existing = reservationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + id));

        Room room = roomRepo.findById(dto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found with ID: " + dto.getRoomId()));

        existing.setGuestName(dto.getGuestName());
        existing.setGuestEmail(dto.getGuestEmail());
        existing.setGuestPhone(dto.getGuestPhone());
        existing.setCheckInDate(dto.getCheckInDate());
        existing.setCheckOutDate(dto.getCheckOutDate());
        existing.setRoom(room);

        return reservationRepo.save(existing);
    }

    // 4. Fetch reservation + linked reviews for Page 2
    public ReservationDetailsDTO getReservationWithReviews(Integer id) {
        Reservation reservation = reservationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + id));
        List<Review> reviews = reviewRepo.findByReservation_ReservationId(id);

        return new ReservationDetailsDTO(reservation, reviews);
    }

    // Loads Room list when opening the "Add New" pop-up/page
    public ReservationFormDTO getAddFormData() {
        List<Room> rooms = roomRepo.findAll();
        return new ReservationFormDTO(null, rooms);
    }

    // Loads existing Reservation + Room list when opening the "Edit" pop-up/page
    public ReservationFormDTO getEditFormData(Integer id) {
        Reservation existing = reservationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + id));
        List<Room> rooms = roomRepo.findAll();
        return new ReservationFormDTO(existing, rooms);
    }

    // 5. Add a new Review for a specific Reservation
    public Review addReviewToReservation(Integer reservationId, ReviewRequestDTO dto) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with ID: " + reservationId));

        Review review = new Review();
        review.setReservation(reservation);
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        review.setReviewDate(dto.getReviewDate() != null ? dto.getReviewDate() : java.time.LocalDate.now());

        return reviewRepo.save(review);
    }
}
