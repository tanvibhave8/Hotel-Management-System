package com.hotelmanagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "room_type")
@Getter
@Setter
public class RoomType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_name", nullable = false)
    private String typeName;

    @Column(name = "description")
    private String description;

    @Column(name = "max_occupancy")
    private Integer maxOccupancy;

    @Column(name = "price_per_night")
    private BigDecimal pricePerNight;

    // MANY-TO-MANY Relationship
    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(
            name = "hotel_room_type",
            joinColumns = @JoinColumn(name = "room_type_id"),
            inverseJoinColumns = @JoinColumn(name = "hotel_id")
    )
    private Set<Hotel> hotels = new HashSet<>();

    // Getters and Setters
//    public Long getId()
//    { return id; }
//    public void setId(Long id) { this.id = id; }
//    public String getTypeName() { return typeName; }
//    public void setTypeName(String typeName) { this.typeName = typeName; }
//    public String getDescription() { return description; }
//    public void setDescription(String description) { this.description = description; }
//    public Integer getMaxOccupancy() { return maxOccupancy; }
//    public void setMaxOccupancy(Integer maxOccupancy) { this.maxOccupancy = maxOccupancy; }
//    public BigDecimal getPricePerNight() { return pricePerNight; }
//    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }
//    public Set<Hotel> getHotels() { return hotels; }
//    public void setHotels(Set<Hotel> hotels) { this.hotels = hotels; }
}
