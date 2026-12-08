package com.hotelmanagement.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RoomTypeResponse {
//    private Integer roomTypeId;
    private String typeName;
    private String description;
    private Integer maxOccupancy;
    private BigDecimal pricePerNight;
}