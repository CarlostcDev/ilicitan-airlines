CREATE TABLE auth_session (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    family_id BINARY(16) NOT NULL,
    refresh_token_hash BINARY(32) NOT NULL,
    client_type ENUM('WEB', 'MOBILE', 'DESKTOP') NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    revoked_at DATETIME(6),
    revocation_reason ENUM('ROTATED', 'LOGOUT', 'TOKEN_REUSE', 'PASSWORD_CHANGED', 'ACCOUNT_DISABLED'),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),

    UNIQUE KEY uq_auth_session_token_hash (refresh_token_hash),
    KEY idx_auth_session_user (user_id, revoked_at, expires_at),
    KEY idx_auth_session_family (family_id, revoked_at),
    KEY idx_auth_session_expires_at (expires_at),

    CONSTRAINT fk_auth_session_user FOREIGN KEY (user_id) REFERENCES user_account(id) ON DELETE CASCADE,
    CONSTRAINT chk_auth_session_expiration CHECK (expires_at > created_at),
    CONSTRAINT chk_auth_session_revocation_date CHECK (revoked_at IS NULL OR revoked_at >= created_at),
    CONSTRAINT chk_auth_session_revocation CHECK ((revoked_at IS NULL AND revocation_reason IS NULL) OR (revoked_at IS NOT NULL AND revocation_reason IS NOT NULL))
) ENGINE=InnoDB;