CREATE TABLE user_passenger_document (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_passenger_id BIGINT UNSIGNED NOT NULL,
    document_type ENUM('PASSPORT', 'ID_CARD', 'OTHER') NOT NULL,
    document_number_encrypted VARBINARY(512) NOT NULL,
    issuing_country CHAR(2) NOT NULL,
    document_expiry_date DATE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    KEY idx_user_passenger_document_passenger (user_passenger_id),
    CONSTRAINT fk_user_passenger_document_passenger FOREIGN KEY (user_passenger_id) REFERENCES user_passenger(id) ON DELETE CASCADE
) ENGINE=InnoDB;
