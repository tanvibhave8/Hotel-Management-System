package com.hotelmanagement.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.hotelmanagement.entity.RoomType;
import com.hotelmanagement.repository.RoomTypeRepository;

@Service
public class RoomTypeService {

    private final RoomTypeRepository roomTypeRepository;

    private static final List<Integer> ALLOWED_PAGE_SIZES =
            List.of(5, 10, 20, 50);

    public RoomTypeService(RoomTypeRepository roomTypeRepository) {
        this.roomTypeRepository = roomTypeRepository;
    }

    // GET: Fetch RoomTypes with search and pagination
    @Transactional(readOnly = true)
    public Page<RoomType> getAllRoomTypes(
            String search, int page, int size) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (!ALLOWED_PAGE_SIZES.contains(size)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be 5, 10, 20 or 50"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("roomTypeId").ascending()
        );

        if (search == null || search.trim().isEmpty()) {
            return roomTypeRepository.findAll(pageable);
        }

        String searchText = search.trim();

        return roomTypeRepository
                .findByTypeNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        searchText,
                        searchText,
                        pageable
                );
    }

    // Filter by maximum price
    @Transactional(readOnly = true)
    public Page<RoomType> getRoomTypesByPrice(
            BigDecimal price, Pageable pageable) {

        return roomTypeRepository
                .findByPricePerNightLessThanEqual(price, pageable);
    }

    // Filter by minimum occupancy
    @Transactional(readOnly = true)
    public Page<RoomType> getRoomTypesByOccupancy(
            Integer occupancy, Pageable pageable) {

        return roomTypeRepository
                .findByMaxOccupancyGreaterThanEqual(occupancy, pageable);
    }

    // POST: Add RoomType
    @Transactional
    public RoomType saveRoomType(RoomType roomType) {
        roomType.setRoomTypeId(null);
        return roomTypeRepository.save(roomType);
    }

    // PUT: Update RoomType
    @Transactional
    public RoomType updateRoomType(
            Integer id, RoomType updatedDetails) {

        RoomType existing = roomTypeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "RoomType not found"
                ));

        existing.setTypeName(updatedDetails.getTypeName());
        existing.setDescription(updatedDetails.getDescription());
        existing.setMaxOccupancy(updatedDetails.getMaxOccupancy());
        existing.setPricePerNight(updatedDetails.getPricePerNight());

        return roomTypeRepository.save(existing);
    }
}
