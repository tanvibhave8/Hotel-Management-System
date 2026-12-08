
package com.hotelmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AmenityRequest {

    @NotBlank(message = "Amenity name is required")
    @Size(max = 255, message = "Amenity name cannot exceed 255 characters")
    private String name;

    @NotBlank(message = "Amenity description is required")
    private String description;

    public AmenityRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
