
package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    // Find rooms by room type
    List<Room> findByRoomTypeId(Integer roomTypeId);

    // Find rooms by availability
    List<Room> findByIsAvailable(Boolean isAvailable);

    // Find rooms by room number
    List<Room> findAllByRoomNumber(Integer roomNumber);
}
