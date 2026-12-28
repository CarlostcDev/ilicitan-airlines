CREATE TABLE api_data (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT UNSIGNED NOT NULL,
    document_type ENUM('PASSPORT', 'ID_CARD', 'OTHER') NOT NULL,
    document_number VARCHAR(50),
    document_number_encrypted VARBINARY(512),
    issuing_country VARCHAR(50) NOT NULL,
    nationality_country VARCHAR(50) NOT NULL,
    document_expiry_date DATE NOT NULL,
    birth_date DATE NOT NULL,
    gender ENUM('MALE', 'FEMALE', 'UNSPECIFIED') NOT NULL DEFAULT 'UNSPECIFIED',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_api_data_ticket (ticket_id),
    CONSTRAINT fk_api_data_ticket FOREIGN KEY (ticket_id) REFERENCES ticket(id) ON DELETE CASCADE
) ENGINE=InnoDB;