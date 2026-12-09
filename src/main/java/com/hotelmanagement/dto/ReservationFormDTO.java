package com.hotelmanagement.dto;


import com.hotelmanagement.entity.Reservation;
import com.hotelmanagement.entity.Room;
import java.util.List;

public class ReservationFormDTO {
    private Reservation reservation; // Null when Adding; populated when Editing
    private List<Room> rooms;        // Populates the Room dropdown in both Add & Edit

    public ReservationFormDTO(Reservation reservation, List<Room> rooms) {
        this.reservation = reservation;
        this.rooms = rooms;
    }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public List<Room> getRooms() { return rooms; }
    public void setRooms(List<Room> rooms) { this.rooms = rooms; }
}