package com.hotelmanagement.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "hotel")
@Getter
@Setter
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hotel_name", nullable = false)
    private String hotelName;

    @Column(name = "location")
    private String location;

    @Column(name = "availability_status")
    private Boolean availabilityStatus;

    @ManyToMany(mappedBy = "hotels", fetch = FetchType.LAZY)
    @JsonIgnore // Prevents infinite recursion in JSON responses
    private Set<RoomType> roomTypes = new HashSet<>();

    // Getters and Setters
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//    public String getHotelName() { return hotelName; }
//    public void setHotelName(String hotelName) { this.hotelName = hotelName; }
//    public String getLocation() { return location; }
//    public void setLocation(String location) { this.location = location; }
//    public Boolean getAvailabilityStatus() { return availabilityStatus; }
//    public void setAvailabilityStatus(Boolean availabilityStatus) { this.availabilityStatus = availabilityStatus; }
//    public Set<RoomType> getRoomTypes() { return roomTypes; }
//    public void setRoomTypes(Set<RoomType> roomTypes) { this.roomTypes = roomTypes; }
}
