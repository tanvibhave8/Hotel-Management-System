package com.hotelmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Entity
@Table(name = "HotelAmenity")
@IdClass(HotelAmenity.HotelAmenityKey.class)
@Getter
@Setter
@NoArgsConstructor
public class HotelAmenity {

    @Id
    @Column(name = "hotel_id")
    private Integer hotelId;

    @Id
    @Column(name = "amenity_id")
    private Integer amenityId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "hotel_id",
            insertable = false,
            updatable = false
    )
    private Hotel hotel;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = "amenity_id",
            insertable = false,
            updatable = false
    )
    private Amenity amenity;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class HotelAmenityKey implements Serializable {

        private Integer hotelId;
        private Integer amenityId;
    }
}