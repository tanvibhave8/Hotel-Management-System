package com.hotelmanagement.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HotelResponse {

    private Integer hotelId;
    private String name;
    private String location;
    private String description;
}