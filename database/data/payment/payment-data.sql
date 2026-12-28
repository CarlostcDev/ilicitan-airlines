INSERT INTO payment (id, reservation_id, method, provider, transaction_reference, amount, status, paid_at_utc, created_at)
SELECT r.id, r.id,
    CASE r.id WHEN 1 THEN 'CARD' WHEN 2 THEN 'PAYPAL' WHEN 4 THEN 'CARD' WHEN 5 THEN 'BIZUM' END,
    'STRIPE', IF(r.status = 'PENDING', NULL, CONCAT('demo_', r.booking_reference, '_001')), r.total_amount,
    CASE r.status WHEN 'CONFIRMED' THEN 'COMPLETED' WHEN 'CANCELLED' THEN 'REFUNDED' ELSE 'PENDING' END,
    CASE r.id
        WHEN 1 THEN '2026-10-20 10:15:30'
        WHEN 2 THEN '2026-10-21 14:32:10'
        WHEN 4 THEN '2026-10-18 09:45:00'
        WHEN 5 THEN '2026-10-23 18:20:45'
    END,
    r.created_at
FROM reservation r
ORDER BY r.id;

INSERT INTO payment_refund (payment_id, amount, status)
SELECT id, amount, 'SIMULATED'
FROM payment
WHERE status = 'REFUNDED'
    AND amount > 0
    AND LEFT(transaction_reference, 5) = 'demo_';

UPDATE reservation r
JOIN payment p ON p.reservation_id = r.id
SET r.updated_at = CASE
    WHEN p.status = 'REFUNDED' THEN p.paid_at_utc + INTERVAL 1 DAY
    ELSE COALESCE(p.paid_at_utc, r.created_at)
END;

INSERT INTO billing_data (id, reservation_id, billing_type, first_name, last_name, company_name, tax_id, address, city, postal_code, country, created_at) VALUES
(1, 1, 'INDIVIDUAL', 'Sofia', 'Martin', NULL, NULL, 'Calle de Alcala 125', 'Madrid', '28009', 'Spain', '2026-10-15 00:00:00'),
(2, 2, 'COMPANY', NULL, NULL, 'NTT Data Spain S.L.U.', 'B82387770', 'Camino de la Fuente de la Mora, 1', 'Madrid', '28050', 'Spain', '2026-10-15 00:00:00'),
(3, 3, 'INDIVIDUAL', 'Emma', 'Wilson', NULL, NULL, '25 Oxford Street', 'London', 'W1D 2DW', 'United Kingdom', '2026-10-15 00:00:00'),
(4, 4, 'INDIVIDUAL', 'Liam', 'Taylor', NULL, NULL, '10 Downing Road', 'London', 'SW1A 2AA', 'United Kingdom', '2026-10-15 00:00:00'),
(5, 5, 'INDIVIDUAL', 'Olivia', 'Garcia', NULL, NULL, 'Calle de Aragon 220', 'Barcelona', '08007', 'Spain', '2026-10-15 00:00:00');
