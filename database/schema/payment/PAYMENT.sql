CREATE TABLE payment (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    reservation_id BIGINT UNSIGNED NOT NULL,
    method ENUM('CARD', 'GOOGLE_PAY', 'PAYPAL', 'REVOLUT_PAY', 'BIZUM', 'PAY_BY_BANK'),
    provider VARCHAR(50) NOT NULL,
    transaction_reference VARCHAR(255),
    amount DECIMAL(10,2) UNSIGNED NOT NULL,
    currency CHAR(3) NOT NULL,
    status ENUM('PENDING', 'PROCESSING', 'AUTHORIZED', 'COMPLETED', 'FAILED', 'CANCELLED', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
    paid_at_utc DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_payment_transaction_reference (transaction_reference),
    UNIQUE KEY uq_payment_reservation (reservation_id),
    CONSTRAINT fk_payment_reservation FOREIGN KEY (reservation_id) REFERENCES reservation(id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_paid CHECK ( status NOT IN ('COMPLETED', 'REFUNDED') OR (method IS NOT NULL AND transaction_reference IS NOT NULL AND paid_at_utc IS NOT NULL))
) ENGINE=InnoDB;