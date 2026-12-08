
package com.hotelmanagement.dto;

public class AmenityResponse {

    private Integer amenityId;
    private String name;
    private String description;

    public AmenityResponse() {
    }

    public AmenityResponse(Integer amenityId, String name, String description) {
        this.amenityId = amenityId;
        this.name = name;
        this.description = description;
    }

    public Integer getAmenityId() {
        return amenityId;
    }

    public void setAmenityId(Integer amenityId) {
        this.amenityId = amenityId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    public AmenityResponse(String name, String description) { this(null,name,description); }
}
