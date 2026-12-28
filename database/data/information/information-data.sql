INSERT INTO baggage_option (id, name, type, weight_kg, length_cm, width_cm, height_cm, price_amount, status) VALUES
(1, 'Artículo personal', 'PERSONAL_ITEM', 7.00, 40, 30, 15, 0.00, 'ACTIVE'),
(2, 'Equipaje de cabina', 'CABIN', 10.00, 55, 40, 23, 45.00, 'ACTIVE'),
(3, 'Equipaje facturado', 'CHECKED', 23.00, 75, 50, 30, 64.99, 'ACTIVE');

INSERT INTO flight_seat (flight_id, seat_id, aircraft_id)
WITH available_seats AS (
    SELECT i.flight_id, i.seat_id, i.aircraft_id, rf.reservation_id,
        ROW_NUMBER() OVER (PARTITION BY i.flight_id ORDER BY i.seat_row, i.seat_letter) AS seat_rank
    FROM reservation_flight rf
    JOIN flight_fare ff ON ff.id = rf.flight_fare_id
    JOIN flight_seat_inventory i ON i.flight_id = rf.flight_id AND i.cabin_class_id = ff.cabin_class_id
    WHERE rf.id IN (1, 3) AND i.status = 'AVAILABLE' AND NOT i.occupied
), passengers AS (
    SELECT reservation_id, COUNT(*) AS quantity
    FROM reservation_passenger
    GROUP BY reservation_id
)
SELECT s.flight_id, s.seat_id, s.aircraft_id
FROM available_seats s
JOIN passengers p ON p.reservation_id = s.reservation_id
WHERE s.seat_rank <= p.quantity
ORDER BY s.flight_id, s.seat_id;

INSERT INTO ticket (id, reservation_flight_id, reservation_passenger_id, flight_seat_id, ticket_number, status, base_fare, taxes, created_at)
WITH passenger_tickets AS (
    SELECT ROW_NUMBER() OVER (ORDER BY rf.id, p.passenger_number) AS id,
        rf.id AS segment_id, p.id AS passenger_id, p.passenger_number, rf.flight_id, ff.cabin_class_id,
        r.status AS reservation_status, r.created_at,
        ff.base_price + cf.surcharge AS fare, rf.id IN (1, 3) AS checked_in
    FROM reservation_flight rf
    JOIN reservation r ON r.id = rf.reservation_id
    JOIN reservation_passenger p ON p.reservation_id = r.id
    JOIN flight_fare ff ON ff.id = rf.flight_fare_id
    JOIN commercial_fare cf ON cf.id = rf.commercial_fare_id
), checkin_seats AS (
    SELECT fs.id, fs.flight_id, s.cabin_class_id,
        ROW_NUMBER() OVER (PARTITION BY fs.flight_id, s.cabin_class_id ORDER BY s.seat_row, s.seat_letter) AS seat_rank
    FROM reservation_flight rf
    JOIN flight_seat fs ON fs.flight_id = rf.flight_id AND fs.status = 'AVAILABLE'
    JOIN seat s ON s.id = fs.seat_id
    WHERE rf.id IN (1, 3)
)
SELECT t.id, t.segment_id, t.passenger_id, s.id,
    LPAD(1234567890000 + t.id, 13, '0'),
    IF(t.checked_in, 'CHECKED_IN', t.reservation_status),
    t.fare - ROUND(t.fare * 0.19, 2), ROUND(t.fare * 0.19, 2), t.created_at
FROM passenger_tickets t
LEFT JOIN checkin_seats s ON t.checked_in AND s.flight_id = t.flight_id AND s.cabin_class_id = t.cabin_class_id
    AND s.seat_rank = t.passenger_number
ORDER BY t.id;

INSERT INTO api_data (id, ticket_id, document_type, document_number, issuing_country, nationality_country, document_expiry_date, birth_date, gender, created_at, updated_at) VALUES
(1, 1, 'PASSPORT', 'TESTSP001', 'Spain', 'Spain', '2032-04-11', '1995-04-12', 'FEMALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(2, 2, 'PASSPORT', 'TESTSP002', 'Spain', 'Spain', '2031-09-24', '1992-09-25', 'MALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(3, 3, 'PASSPORT', 'TESTSP001', 'Spain', 'Spain', '2032-04-11', '1995-04-12', 'FEMALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(4, 4, 'PASSPORT', 'TESTSP002', 'Spain', 'Spain', '2031-09-24', '1992-09-25', 'MALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(5, 5, 'ID_CARD', 'TESTSP003', 'Spain', 'Spain', '2030-02-17', '1988-02-18', 'MALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(6, 6, 'ID_CARD', 'TESTSP003', 'Spain', 'Spain', '2030-02-17', '1988-02-18', 'MALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(7, 10, 'PASSPORT', 'TESTSP004', 'Spain', 'Spain', '2031-06-13', '1987-06-14', 'FEMALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(8, 11, 'PASSPORT', 'TESTSP005', 'Spain', 'Spain', '2030-03-08', '1985-03-09', 'MALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(9, 12, 'PASSPORT', 'TESTSP006', 'Spain', 'Spain', '2030-12-01', '2015-12-02', 'UNSPECIFIED', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(10, 13, 'PASSPORT', 'TESTSP004', 'Spain', 'Spain', '2031-06-13', '1987-06-14', 'FEMALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(11, 14, 'PASSPORT', 'TESTSP005', 'Spain', 'Spain', '2030-03-08', '1985-03-09', 'MALE', '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(12, 15, 'PASSPORT', 'TESTSP006', 'Spain', 'Spain', '2030-12-01', '2015-12-02', 'UNSPECIFIED', '2026-10-15 00:00:00', '2026-10-15 00:00:00');

INSERT INTO baggage (id, ticket_id, baggage_option_id, quantity, weight_kg, unit_price, created_at)
SELECT b.id, b.ticket_id, b.option_id, b.quantity, b.weight_kg, bo.price_amount, '2026-10-15 00:00:00'
FROM (VALUES
    (1, 1, 3, 1, 21.40), (2, 1, 2, 1, 8.20), (3, 2, 3, 1, 20.80), (4, 2, 2, 1, 7.60), (5, 2, 1, 1, 3.80),
    (6, 3, 3, 1, 21.40), (7, 3, 2, 1, 8.20), (8, 4, 3, 1, 20.80), (9, 4, 2, 1, 7.60), (10, 4, 1, 1, 3.80),
    (11, 5, 3, 1, 22.50), (12, 5, 2, 1, 9.00), (13, 6, 3, 1, 22.50), (14, 6, 2, 1, 9.00), (15, 10, 3, 1, 22.80),
    (16, 10, 2, 1, 8.90), (17, 11, 3, 2, 40.10), (18, 11, 2, 1, 8.50), (19, 12, 3, 1, 15.80), (20, 12, 2, 1, 5.50),
    (21, 13, 3, 1, 22.80), (22, 13, 2, 1, 8.90), (23, 14, 3, 2, 40.10), (24, 14, 2, 1, 8.50), (25, 15, 3, 1, 15.80),
    (26, 15, 2, 1, 5.50)
) AS b (id, ticket_id, option_id, quantity, weight_kg)
JOIN baggage_option bo ON bo.id = b.option_id;

INSERT INTO checkin (id, ticket_id, status, checked_in_at_utc, created_at, updated_at)
SELECT t.id, t.id,
    CASE t.status WHEN 'CHECKED_IN' THEN 'COMPLETED' WHEN 'CANCELLED' THEN 'CANCELLED' ELSE 'INACTIVE' END,
    IF(t.status = 'CHECKED_IN', f.scheduled_departure_utc - INTERVAL 24 HOUR, NULL),
    t.created_at,
    IF(t.status = 'CHECKED_IN', f.scheduled_departure_utc - INTERVAL 24 HOUR, t.created_at)
FROM ticket t
JOIN reservation_flight rf ON rf.id = t.reservation_flight_id
JOIN flight f ON f.id = rf.flight_id
ORDER BY t.id;

INSERT INTO boarding_pass (id, checkin_id, qr_token, terminal, gate, boarding_group, boarding_zone, issued_at_utc)
SELECT ROW_NUMBER() OVER (ORDER BY id), id, CONCAT('ILBP-2027-', LPAD(id, 6, '0'), '-TEST'),
    'T4S', IF(id = 5, 'A12', 'B24'), '1', '1', checked_in_at_utc
FROM checkin
WHERE status = 'COMPLETED'
ORDER BY id;

UPDATE reservation_flight rf
JOIN (
    SELECT t.reservation_flight_id, SUM(t.total_amount + COALESCE(b.amount, 0)) AS amount
    FROM ticket t
    LEFT JOIN (
        SELECT ticket_id, SUM(quantity * unit_price) AS amount
        FROM baggage
        GROUP BY ticket_id
    ) b ON b.ticket_id = t.id
    GROUP BY t.reservation_flight_id
) totals ON totals.reservation_flight_id = rf.id
SET rf.price_amount = totals.amount;

UPDATE reservation r
JOIN (
    SELECT reservation_id, SUM(price_amount) AS amount
    FROM reservation_flight
    GROUP BY reservation_id
) totals ON totals.reservation_id = r.id
SET r.total_amount = totals.amount, r.updated_at = r.created_at;
