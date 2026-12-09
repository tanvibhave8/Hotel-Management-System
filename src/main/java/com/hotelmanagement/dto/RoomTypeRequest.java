//package com.hotelmanagement.dto;
//
//public class RoomTypeRequest {
//}
package com.hotelmanagement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class RoomTypeRequest {

    @NotBlank
    private String typeName;

    @NotBlank
    private String description;

    @NotNull
    @Positive
    private Integer maxOccupancy;

    @NotNull
    @Positive
    private BigDecimal pricePerNight;
}
