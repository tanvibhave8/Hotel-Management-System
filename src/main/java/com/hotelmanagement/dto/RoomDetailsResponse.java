
package com.hotelmanagement.dto;

import java.util.List;

public class RoomDetailsResponse {

    private RoomResponse room;
    private List<ReservationHistoryResponse> reservations;

    public RoomDetailsResponse(
            RoomResponse room,
            List<ReservationHistoryResponse> reservations) {
        this.room = room;
        this.reservations = reservations;
    }

    public RoomResponse getRoom() {
        return room;
    }

    public List<ReservationHistoryResponse> getReservations() {
        return reservations;
    }
}

