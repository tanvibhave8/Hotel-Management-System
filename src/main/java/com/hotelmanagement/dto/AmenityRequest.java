
package com.hotelmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class AmenityRequest {

    @NotBlank(message = "Amenity name is required")
    @Size(max = 255, message = "Amenity name cannot exceed 255 characters")
    private String name;

    @NotBlank(message = "Amenity description is required")
    private String description;
}
