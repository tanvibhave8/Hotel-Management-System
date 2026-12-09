
package com.hotelmanagement.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class HotelAmenityId implements Serializable {

    @Column(name = "hotel_id")
    private Integer hotelId;

    @Column(name = "amenity_id")
    private Integer amenityId;

    public HotelAmenityId() {
    }

    public HotelAmenityId(Integer hotelId, Integer amenityId) {
        this.hotelId = hotelId;
        this.amenityId = amenityId;
    }

    public Integer getHotelId() {
        return hotelId;
    }

    public void setHotelId(Integer hotelId) {
        this.hotelId = hotelId;
    }

    public Integer getAmenityId() {
        return amenityId;
    }

    public void setAmenityId(Integer amenityId) {
        this.amenityId = amenityId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;

        if (!(object instanceof HotelAmenityId)) return false;

        HotelAmenityId that = (HotelAmenityId) object;

        return Objects.equals(hotelId, that.hotelId)
                && Objects.equals(amenityId, that.amenityId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hotelId, amenityId);
    }
}
