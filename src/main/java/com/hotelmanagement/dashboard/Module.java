package com.hotelmanagement.dashboard;

import java.util.List;

public record Module(String slug, String member, String initials, String title, String table, String id,
              List<Field> fields, List<Related> related) {
    public record Field(String name, String label, String type, int maxLength, boolean required,
                 String referenceTable, String referenceLabel) {}
    record Related(String title, String query) {}

    public static final List<Module> ALL = List.of(
        new Module("hotels", "Mayuri", "M", "Hotels", "Hotel", "hotel_id",
            List.of(text("name", "Name", 255, true), text("location", "Location", 255, true),
                    description("description", "Description")),
            List.of(new Related("Hotel amenities", """
                SELECT a.amenity_id, a.name, a.description FROM HotelAmenity ha
                JOIN Amenity a ON a.amenity_id = ha.amenity_id
                WHERE ha.hotel_id = ? ORDER BY a.amenity_id
                """))),
        new Module("room-types", "Aravind", "A", "Room types", "RoomType", "room_type_id",
            List.of(text("type_name", "Type name", 255, true), description("description", "Description"),
                    field("max_occupancy", "Maximum occupancy", "number"),
                    field("price_per_night", "Price per night", "decimal")),
            List.of(new Related("Hotels offering this room type", """
                SELECT h.hotel_id, h.name, h.location, h.description FROM Hotel_Room_Type ht
                JOIN Hotel h ON h.hotel_id = ht.hotel_id
                WHERE ht.room_type_id = ? ORDER BY h.hotel_id
                """))),
        new Module("rooms", "Jeevan", "J", "Rooms", "Room", "room_id",
            List.of(field("room_number", "Room number", "number"),
                    reference("room_type_id", "Room type", "RoomType", "type_name"),
                    field("is_available", "Available", "boolean")),
            List.of(new Related("Reservations", """
                SELECT reservation_id, guest_name, check_in_date, check_out_date FROM Reservation
                WHERE room_id = ? ORDER BY check_in_date, reservation_id
                """), new Related("Room amenities", """
                SELECT a.amenity_id, a.name, a.description FROM RoomAmenity ra
                JOIN Amenity a ON a.amenity_id = ra.amenity_id
                WHERE ra.room_id = ? ORDER BY a.amenity_id
                """))),
        new Module("reservations", "Shruti", "S", "Reservations", "Reservation", "reservation_id",
            List.of(text("guest_name", "Guest name", 255, true),
                    new Field("guest_email", "Guest email", "email", 255, false, null, null),
                    text("guest_phone", "Guest phone", 20, false),
                    field("check_in_date", "Check-in date", "date"),
                    field("check_out_date", "Check-out date", "date"),
                    reference("room_id", "Room", "Room", "room_number")),
            List.of(new Related("Reviews", """
                SELECT review_id, rating, comment, review_date FROM Review
                WHERE reservation_id = ? ORDER BY review_date, review_id
                """))),
        new Module("amenities", "Tanvi", "T", "Amenities", "Amenity", "amenity_id",
            List.of(text("name", "Name", 255, true), description("description", "Description")),
            List.of(new Related("Hotels with this amenity", """
                SELECT h.hotel_id, h.name, h.location, h.description FROM HotelAmenity ha
                JOIN Hotel h ON h.hotel_id = ha.hotel_id
                WHERE ha.amenity_id = ? ORDER BY h.hotel_id
                """)))
    );

    private static Field text(String name, String label, int maxLength, boolean required) {
        return new Field(name, label, "text", maxLength, required, null, null);
    }

    private static Field description(String name, String label) {
        return new Field(name, label, "textarea", 16000, false, null, null);
    }

    private static Field field(String name, String label, String type) {
        return new Field(name, label, type, 0, true, null, null);
    }

    private static Field reference(String name, String label, String table, String column) {
        return new Field(name, label, "reference", 0, true, table, column);
    }
}
