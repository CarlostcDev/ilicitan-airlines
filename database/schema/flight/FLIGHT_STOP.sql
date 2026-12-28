CREATE TABLE flight_stop (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    flight_id BIGINT UNSIGNED NOT NULL,
    airport_id BIGINT UNSIGNED NOT NULL,
    stop_number TINYINT UNSIGNED NOT NULL,
    scheduled_arrival_utc DATETIME(0) NOT NULL,
    scheduled_departure_utc DATETIME(0) NOT NULL,
    UNIQUE KEY uq_flight_stop_number (flight_id, stop_number),
    CONSTRAINT fk_flight_stop_flight FOREIGN KEY (flight_id) REFERENCES flight(id) ON DELETE CASCADE,
    CONSTRAINT fk_flight_stop_airport FOREIGN KEY (airport_id) REFERENCES airport(id),
    CONSTRAINT chk_flight_stop_number CHECK (stop_number > 0),
    CONSTRAINT chk_flight_stop_schedule CHECK (scheduled_departure_utc > scheduled_arrival_utc)
) ENGINE=InnoDB;
