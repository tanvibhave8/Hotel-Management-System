package com.hotelmanagement.dto;

import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Review;
import java.util.List;

public class ReservationDetailsDTO {
    private Reservation reservation;
    private List<Review> reviews;

    public ReservationDetailsDTO(Reservation reservation, List<Review> reviews) {
        this.reservation = reservation;
        this.reviews = reviews;
    }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public List<Review> getReviews() { return reviews; }
    public void setReviews(List<Review> reviews) { this.reviews = reviews; }
}