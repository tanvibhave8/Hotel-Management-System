
package com.hotelmanagement.dto;

public class HotelResponse {

    private Integer hotelId;
    private String name;
    private String location;
    private String description;

    public HotelResponse() {
    }

    public HotelResponse(
            Integer hotelId,
            String name,
            String location,
            String description) {

        this.hotelId = hotelId;
        this.name = name;
        this.location = location;
        this.description = description;
    }

    public Integer getHotelId() {
        return hotelId;
    }

    public void setHotelId(Integer hotelId) {
        this.hotelId = hotelId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
