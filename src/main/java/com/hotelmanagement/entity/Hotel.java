package com.hotelmanagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonBackReference;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Hotel")
@Getter
@Setter
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hotel_id")
    private Integer hotelId;

    @Column(name = "name")
    private String name;

    @Column(name = "hotel_name")
    private String hotelName;

    @Column(name = "location")
    private String location;

    @Column(name = "description")
    private String description;

    @Column(name = "availability_status")   // 👈 THE FIELD THAT WAS MISSING
    private Boolean availabilityStatus;

    @ManyToMany
    @JoinTable(
            name = "Hotel_Room_Type",
            joinColumns = @JoinColumn(
                    name = "hotel_id",
                    referencedColumnName = "hotel_id"
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "room_type_id",
                    referencedColumnName = "room_type_id"
            )
    )
    @JsonBackReference
    private Set<RoomType> roomTypes = new HashSet<>();
}