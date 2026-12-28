CREATE TABLE flight_fare (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    flight_id BIGINT UNSIGNED NOT NULL,
    cabin_class_id BIGINT UNSIGNED NOT NULL,
    base_price DECIMAL(10,2) UNSIGNED NOT NULL,
    baggage_allowance_kg DECIMAL(5,2) UNSIGNED NOT NULL DEFAULT 7,
    UNIQUE KEY uq_flight_fare_id_flight (id, flight_id),
    UNIQUE KEY uq_flight_fare_flight_cabin (flight_id, cabin_class_id),
    CONSTRAINT fk_flight_fare_flight FOREIGN KEY (flight_id) REFERENCES flight(id) ON DELETE CASCADE,
    CONSTRAINT fk_flight_fare_cabin_class FOREIGN KEY (cabin_class_id) REFERENCES cabin_class(id)
) ENGINE=InnoDB;
