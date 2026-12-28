CREATE TABLE user_passenger (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    birth_date DATE,
    gender ENUM('MALE', 'FEMALE', 'UNSPECIFIED') NOT NULL DEFAULT 'UNSPECIFIED',
    nationality_country CHAR(2),
    is_self BOOLEAN NOT NULL DEFAULT FALSE,
    self_slot TINYINT GENERATED ALWAYS AS (CASE WHEN is_self = TRUE THEN 1 ELSE NULL END) VIRTUAL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_user_passenger_self (user_id, self_slot),
    CONSTRAINT chk_user_passenger_is_self CHECK (is_self IN (0, 1)),
    CONSTRAINT fk_user_passenger_user FOREIGN KEY (user_id) REFERENCES user_account(id) ON DELETE CASCADE
) ENGINE=InnoDB;
