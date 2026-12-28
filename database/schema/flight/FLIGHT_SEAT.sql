CREATE TABLE flight_seat (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    flight_id BIGINT UNSIGNED NOT NULL,
    seat_id BIGINT UNSIGNED NOT NULL,
    aircraft_id BIGINT UNSIGNED NOT NULL,
    status ENUM('AVAILABLE', 'BLOCKED') NOT NULL DEFAULT 'AVAILABLE',
    extra_price DECIMAL(10,2) UNSIGNED,
    UNIQUE KEY uq_flight_seat (flight_id, seat_id),
    CONSTRAINT fk_flight_seat_flight FOREIGN KEY (flight_id, aircraft_id) REFERENCES flight(id, aircraft_id) ON DELETE CASCADE,
    CONSTRAINT fk_flight_seat_seat FOREIGN KEY (seat_id, aircraft_id) REFERENCES seat(id, aircraft_id)
) ENGINE=InnoDB;
