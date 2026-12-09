CREATE TABLE IF NOT EXISTS Hotel (
    hotel_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255),
    location VARCHAR(255),
    description TEXT
    -- Add other fields as needed
);

CREATE TABLE IF NOT EXISTS RoomType (
    room_type_id INT PRIMARY KEY AUTO_INCREMENT,
    type_name VARCHAR(255),
    description TEXT,
    max_occupancy INT,
    price_per_night DECIMAL(10, 2)
    -- Add other fields as needed
);

CREATE TABLE IF NOT EXISTS Room (
    room_id INT PRIMARY KEY AUTO_INCREMENT,
    room_number INT,
    room_type_id INT,
    is_available BOOLEAN,
    FOREIGN KEY (room_type_id) REFERENCES RoomType(room_type_id)
    -- Add other fields as needed
);

CREATE TABLE IF NOT EXISTS Reservation (
    reservation_id INT PRIMARY KEY AUTO_INCREMENT,
    guest_name VARCHAR(255),
    guest_email VARCHAR(255),
    guest_phone VARCHAR(20),
    check_in_date DATE,
    check_out_date DATE,
    room_id INT,
    FOREIGN KEY (room_id) REFERENCES Room(room_id)
    -- Add other fields as needed
);

CREATE TABLE IF NOT EXISTS Amenity (
    amenity_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255),
    description TEXT
    -- Add other fields as needed
);

CREATE TABLE IF NOT EXISTS HotelAmenity (
    hotel_id INT,
    amenity_id INT,
    PRIMARY KEY (hotel_id, amenity_id),
    FOREIGN KEY (hotel_id) REFERENCES Hotel(hotel_id),
    FOREIGN KEY (amenity_id) REFERENCES Amenity(amenity_id)
);

CREATE TABLE IF NOT EXISTS RoomAmenity (
    room_id INT,
    amenity_id INT,
    FOREIGN KEY (room_id) REFERENCES Room(room_id),
    FOREIGN KEY (amenity_id) REFERENCES Amenity(amenity_id),
    PRIMARY KEY (room_id, amenity_id)
);

CREATE TABLE IF NOT EXISTS Payment (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    reservation_id INT,
    amount DECIMAL(10, 2),
    payment_date DATE,
    payment_status VARCHAR(50),
    FOREIGN KEY (reservation_id) REFERENCES Reservation(reservation_id)
    -- Add other fields as needed
);

CREATE TABLE IF NOT EXISTS Review (
    review_id INT PRIMARY KEY AUTO_INCREMENT,
    reservation_id INT,
    rating INT,
    comment TEXT,
    review_date DATE,
    FOREIGN KEY (reservation_id) REFERENCES Reservation(reservation_id)
    -- Add other fields as needed
);

CREATE TABLE IF NOT EXISTS Hotel_Room_Type (
    hotel_id INT,
    room_type_id INT,

    PRIMARY KEY (hotel_id, room_type_id),

    FOREIGN KEY (hotel_id)
        REFERENCES Hotel(hotel_id),

    FOREIGN KEY (room_type_id)
        REFERENCES RoomType(room_type_id)
);
CREATE TABLE IF NOT EXISTS DemoSeed (version INT PRIMARY KEY);
