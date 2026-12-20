CREATE TABLE auth_password_reset (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    token_hash BINARY(32) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    consumed_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_auth_password_reset_user (user_id),
    UNIQUE KEY uq_auth_password_reset_token_hash (token_hash),
    KEY idx_auth_password_reset_expiration (expires_at),
    CONSTRAINT fk_auth_password_reset_user FOREIGN KEY (user_id) REFERENCES user_account(id) ON DELETE CASCADE,
    CONSTRAINT chk_auth_password_reset_expiration CHECK (expires_at > created_at),
    CONSTRAINT chk_auth_password_reset_consumption CHECK (consumed_at IS NULL OR (consumed_at >= created_at AND consumed_at < expires_at))
) ENGINE=InnoDB;