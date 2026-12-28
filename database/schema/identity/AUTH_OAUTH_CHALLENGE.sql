CREATE TABLE auth_oauth_challenge (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nonce_hash BINARY(32) NOT NULL,
    provider ENUM('GOOGLE', 'APPLE') NOT NULL,
    client_type ENUM('WEB', 'MOBILE', 'DESKTOP') NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_auth_oauth_challenge_nonce (nonce_hash),
    KEY idx_auth_oauth_challenge_expires_at (expires_at),
    CONSTRAINT chk_auth_oauth_challenge_expiration CHECK (expires_at > created_at)
) ENGINE=InnoDB;
