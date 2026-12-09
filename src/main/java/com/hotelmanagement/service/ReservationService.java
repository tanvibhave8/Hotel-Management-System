package com.hotelmanagement.service;

import com.hotelmanagement.dto.*;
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

    public Page<Reservation> getPaginatedReservations(int page, int size, String keyword) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("reservationId").ascending());
        if (keyword != null && !keyword.trim().isEmpty()) {
            String term = keyword.trim();
            return reservationRepo.findByGuestNameContainingIgnoreCaseOrGuestEmailContainingIgnoreCase(
                    term, term, pageable);
        }
        return reservationRepo.findAll(pageable);
    }

    public Reservation getReservationById(Integer id) {
        return reservationRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reservation not found with ID: " + id));
    }

    public ReservationFormDTO getAddFormData() {
        return new ReservationFormDTO(null, roomRepo.findAll());
    }

    public Reservation createReservation(ReservationRequestDTO dto) {
        Reservation reservation = new Reservation();
        mapDtoToEntity(dto, reservation, findRoomOrThrow(dto.getRoomId()));
        return reservationRepo.save(reservation);
    }

    public ReservationFormDTO getEditFormData(Integer id) {
        return new ReservationFormDTO(getReservationById(id), roomRepo.findAll());
    }

    public Reservation updateReservation(Integer id, ReservationRequestDTO dto) {
        Reservation existing = getReservationById(id);
        mapDtoToEntity(dto, existing, findRoomOrThrow(dto.getRoomId()));
        return reservationRepo.save(existing);
    }

    public ReservationDetailsDTO getReservationWithReviews(Integer id) {
        Reservation reservation = getReservationById(id);
        List<Review> reviews = reviewRepo.findByReservation_ReservationId(id);
        return new ReservationDetailsDTO(reservation, reviews);
    }

    private Room findRoomOrThrow(Integer roomId) {
        return roomRepo.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room not found with ID: " + roomId));
    }

    private void mapDtoToEntity(ReservationRequestDTO dto, Reservation target, Room room) {
        target.setGuestName(dto.getGuestName());
        target.setGuestEmail(dto.getGuestEmail());
        target.setGuestPhone(dto.getGuestPhone());
        target.setCheckInDate(dto.getCheckInDate());
        target.setCheckOutDate(dto.getCheckOutDate());
        target.setRoom(room);
    }


}