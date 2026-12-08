package com.hotelmanagement.dto;

public class RoomResponse {

    private Integer roomNumber;
    private Integer roomTypeId;
    private Boolean isAvailable;

    public RoomResponse(Integer roomNumber, Integer roomTypeId, Boolean isAvailable) {
        this.roomNumber = roomNumber;
        this.roomTypeId = roomTypeId;
        this.isAvailable = isAvailable;
    }

    public Integer getRoomNumber() {
        return roomNumber;
    }

    public Integer getRoomTypeId() {
        return roomTypeId;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }
}