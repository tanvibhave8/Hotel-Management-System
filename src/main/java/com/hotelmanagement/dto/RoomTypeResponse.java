//package com.hotelmanagement.dto;
//
//public class RoomTypeResponse {
//}
package com.hotelmanagement.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoomTypeResponse {

    private String typeName;
    private String description;
    private Integer maxOccupancy;
    private BigDecimal pricePerNight;
}
