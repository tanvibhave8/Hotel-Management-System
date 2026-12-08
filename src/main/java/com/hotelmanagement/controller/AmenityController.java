
package com.hotelmanagement.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.hotelmanagement.entity.Amenity;
import com.hotelmanagement.service.AmenityService;

@Controller
@RequestMapping("/amenities")
public class AmenityController {

    private final AmenityService amenityService;

    public AmenityController(AmenityService amenityService) {
        this.amenityService = amenityService;
    }

    @GetMapping
    public String showAmenities(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        // Validate pagination parameters
        if (page < 0) {
            page = 0;
        }

        if (size != 5 && size != 10 && size != 20 && size != 50) {
            size = 10;
        }

        // Fetch amenity records
        Page<Amenity> amenities =
                amenityService.getAmenities(search, page, size);

        // Handle page number exceeding available pages
        if (amenities.getTotalPages() > 0 &&
                page >= amenities.getTotalPages()) {

            page = amenities.getTotalPages() - 1;

            amenities = amenityService.getAmenities(search, page, size);
        }

        // Send data to Thymeleaf
        model.addAttribute("amenities", amenities);
        model.addAttribute("search", search);
        model.addAttribute("pageSize", size);

        return "amenities";
    }
}
