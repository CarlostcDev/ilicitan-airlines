CREATE TABLE auth_email_verification (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    code_hash BINARY(32) NOT NULL,
    failed_attempts INT UNSIGNED NOT NULL DEFAULT 0,
    sent_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    consumed_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_auth_email_verification_email (email),
    KEY idx_auth_email_verification_expires_at (expires_at),
    CONSTRAINT chk_auth_email_verification_expiration CHECK (expires_at > created_at),
    CONSTRAINT chk_auth_email_verification_consumption CHECK (consumed_at IS NULL OR (consumed_at >= created_at AND consumed_at < expires_at))
) ENGINE=InnoDB;
