CREATE TABLE aircraft_model_cabin (
    aircraft_model_id BIGINT UNSIGNED NOT NULL,
    cabin_class_id BIGINT UNSIGNED NOT NULL,
    seat_count SMALLINT UNSIGNED NOT NULL,
    seat_letters VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    PRIMARY KEY (aircraft_model_id, cabin_class_id),
    CONSTRAINT fk_model_cabin_model FOREIGN KEY (aircraft_model_id) REFERENCES aircraft_model(id),
    CONSTRAINT fk_model_cabin_class FOREIGN KEY (cabin_class_id) REFERENCES cabin_class(id),
    CONSTRAINT chk_model_cabin_seat_count CHECK (seat_count > 0),
    CONSTRAINT chk_model_cabin_letters CHECK (seat_letters REGEXP '^[A-Z]{1,10}$')
) ENGINE=InnoDB;
