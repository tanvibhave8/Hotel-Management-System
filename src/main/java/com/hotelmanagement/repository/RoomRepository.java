
package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Room;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {

    Page<Room> findByRoomNumber(
            Integer roomNumber,
            Pageable pageable
    );

    Page<Room> findByRoomTypeId(
            Integer roomTypeId,
            Pageable pageable
    );

    Page<Room> findByIsAvailable(
            Boolean isAvailable,
            Pageable pageable
    );

    Page<Room> findByRoomTypeIdAndIsAvailable(
            Integer roomTypeId,
            Boolean isAvailable,
            Pageable pageable
    );
}
