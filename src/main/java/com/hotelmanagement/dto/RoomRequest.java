
package com.hotelmanagement.dto;

public class RoomRequest {

    private Integer roomNumber;

    private Integer roomTypeId;

    private Boolean isAvailable;

    // Default Constructor
    public RoomRequest() {
    }

    // Parameterized Constructor
    public RoomRequest(
            Integer roomNumber,
            Integer roomTypeId,
            Boolean isAvailable) {

        this.roomNumber = roomNumber;
        this.roomTypeId = roomTypeId;
        this.isAvailable = isAvailable;
    }

    // Getters and Setters
    public Integer getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(Integer roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Integer getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(Integer roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
}
