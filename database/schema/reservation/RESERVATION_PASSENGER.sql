CREATE TABLE reservation_passenger (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    reservation_id BIGINT UNSIGNED NOT NULL,
    passenger_number TINYINT UNSIGNED NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    birth_date DATE NOT NULL,
    gender ENUM('MALE', 'FEMALE', 'UNSPECIFIED') NOT NULL DEFAULT 'UNSPECIFIED',
    nationality_country CHAR(2) NOT NULL,
    document_type ENUM('PASSPORT', 'ID_CARD', 'OTHER'),
    document_number_encrypted VARBINARY(512),
    issuing_country CHAR(2),
    document_expiry_date DATE,
    email VARCHAR(255),
    phone VARCHAR(30),
    UNIQUE KEY uq_reservation_passenger_number (reservation_id, passenger_number),
    CONSTRAINT fk_reservation_passenger_reservation FOREIGN KEY (reservation_id) REFERENCES reservation(id) ON DELETE CASCADE,
    CONSTRAINT chk_reservation_passenger_number CHECK (passenger_number > 0),
    CONSTRAINT chk_reservation_passenger_document CHECK (
        (document_type IS NULL AND document_number_encrypted IS NULL AND issuing_country IS NULL AND document_expiry_date IS NULL)
        OR
        (document_type IS NOT NULL AND document_number_encrypted IS NOT NULL AND issuing_country IS NOT NULL AND document_expiry_date IS NOT NULL)
    )
) ENGINE=InnoDB;
