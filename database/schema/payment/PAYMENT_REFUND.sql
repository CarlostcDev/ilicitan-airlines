CREATE TABLE payment_refund (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    payment_id BIGINT UNSIGNED NOT NULL,
    amount DECIMAL(10,2) UNSIGNED NOT NULL,
    status ENUM('PENDING', 'SUCCEEDED', 'FAILED', 'SIMULATED') NOT NULL DEFAULT 'PENDING',
    provider_reference VARCHAR(255),
    attempts INT UNSIGNED NOT NULL DEFAULT 0,
    next_attempt_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_payment_refund_payment (payment_id),
    UNIQUE KEY uq_payment_refund_reference (provider_reference),
    KEY idx_payment_refund_due (status, next_attempt_at),
    CONSTRAINT fk_payment_refund_payment FOREIGN KEY (payment_id) REFERENCES payment(id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_refund_amount CHECK (amount > 0),
    CONSTRAINT chk_payment_refund_pending CHECK (
        (status = 'PENDING' AND next_attempt_at IS NOT NULL)
        OR (status <> 'PENDING' AND next_attempt_at IS NULL)
    )
) ENGINE=InnoDB;