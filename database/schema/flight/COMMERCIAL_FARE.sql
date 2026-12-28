CREATE TABLE commercial_fare (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL,
    surcharge DECIMAL(10,2) UNSIGNED NOT NULL DEFAULT 0,
    refundable BOOLEAN NOT NULL DEFAULT FALSE,
    changeable BOOLEAN NOT NULL DEFAULT FALSE,
    starlink BOOLEAN NOT NULL DEFAULT FALSE,
    free_seat_selection BOOLEAN NOT NULL DEFAULT FALSE,
    free_meal BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE KEY uq_commercial_fare_code (code),
    CONSTRAINT chk_commercial_fare_flags CHECK (refundable IN (0, 1) AND changeable IN (0, 1) AND starlink IN (0, 1) AND free_seat_selection IN (0, 1) AND free_meal IN (0, 1))
) ENGINE=InnoDB;
