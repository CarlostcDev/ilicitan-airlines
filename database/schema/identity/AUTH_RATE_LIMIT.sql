CREATE TABLE auth_rate_limit (
    scope VARCHAR(40) NOT NULL,
    subject_hash BINARY(32) NOT NULL,
    window_start DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    request_count INT UNSIGNED NOT NULL DEFAULT 1,
    PRIMARY KEY (scope, subject_hash, window_start),
    KEY idx_auth_rate_limit_expiration (expires_at),
    CONSTRAINT chk_auth_rate_limit_expiration CHECK (expires_at > window_start),
    CONSTRAINT chk_auth_rate_limit_count CHECK (request_count > 0)
) ENGINE=InnoDB;