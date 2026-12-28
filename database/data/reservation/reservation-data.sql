INSERT INTO reservation (id, user_id, booking_reference, status, contact_email, contact_phone, total_amount, created_at, updated_at) VALUES
(1, 1, 'IL7K2A', 'CONFIRMED', 'sofia.martin@example.com', '+34600111222', 0.00, '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(2, 2, 'IL8M3Q', 'CONFIRMED', 'daniel.lopez@example.com', '+34600222333', 0.00, '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(3, 3, 'IL9P4R', 'PENDING', 'emma.wilson@example.com', '+34600333444', 0.00, '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(4, NULL, 'IL2X6B', 'CANCELLED', 'liam.taylor@example.com', '+34600444555', 0.00, '2026-10-15 00:00:00', '2026-10-15 00:00:00'),
(5, 5, 'IL5N8C', 'CONFIRMED', 'olivia.garcia@example.com', '+34600555666', 0.00, '2026-10-15 00:00:00', '2026-10-15 00:00:00');

INSERT INTO reservation_passenger (id, reservation_id, passenger_number, first_name, last_name, birth_date, gender, nationality_country, email, phone) VALUES
(1, 1, 1, 'Sofia', 'Martin', '1995-04-12', 'FEMALE', 'ES', 'sofia.martin@example.com', '+34600111222'),
(2, 1, 2, 'Daniel', 'Martin', '1992-09-25', 'MALE', 'ES', 'daniel.martin@example.com', '+34600111223'),
(3, 2, 1, 'Daniel', 'Lopez', '1988-02-18', 'MALE', 'ES', 'daniel.lopez@example.com', '+34600222333'),
(4, 3, 1, 'Emma', 'Wilson', '1999-07-05', 'FEMALE', 'GB', 'emma.wilson@example.com', '+34600333444'),
(5, 4, 1, 'Liam', 'Taylor', '1990-11-21', 'MALE', 'GB', 'liam.taylor@example.com', '+34600444555'),
(6, 5, 1, 'Olivia', 'Garcia', '1987-06-14', 'FEMALE', 'ES', 'olivia.garcia@example.com', '+34600555666'),
(7, 5, 2, 'Lucas', 'Garcia', '1985-03-09', 'MALE', 'ES', 'lucas.garcia@example.com', '+34600555667'),
(8, 5, 3, 'Noa', 'Garcia', '2015-12-02', 'UNSPECIFIED', 'ES', NULL, NULL);

INSERT INTO reservation_flight (id, reservation_id, flight_id, flight_fare_id, commercial_fare_id, segment_number, status, price_amount)
WITH itinerary AS (
    SELECT 1 AS id, 1 AS reservation_id, 1 AS origin_id, 20 AS destination_id, CAST('2027-06-02' AS DATE) AS departure_date, 1 AS segment_number, 1 AS commercial_fare_id
    UNION ALL SELECT 2, 1, 20, 1, '2027-06-08', 2, 1
    UNION ALL SELECT 3, 2, 1, 17, '2027-06-01', 1, 1
    UNION ALL SELECT 4, 2, 17, 1, '2027-06-07', 2, 1
    UNION ALL SELECT 5, 3, 1, 6, '2027-06-18', 1, 1
    UNION ALL SELECT 6, 4, 1, 22, '2027-06-21', 1, 2
    UNION ALL SELECT 7, 4, 22, 1, '2027-06-26', 2, 2
    UNION ALL SELECT 8, 5, 2, 21, '2027-06-08', 1, 1
    UNION ALL SELECT 9, 5, 21, 2, '2027-06-15', 2, 1
)
SELECT i.id, i.reservation_id, f.id, ff.id, i.commercial_fare_id, i.segment_number, r.status, 0
FROM itinerary i
JOIN reservation r ON r.id = i.reservation_id
JOIN flight f ON f.id = (
    SELECT departure.id
    FROM flight departure
    WHERE departure.origin_airport_id = i.origin_id AND departure.destination_airport_id = i.destination_id
        AND departure.scheduled_departure_utc >= i.departure_date
        AND departure.scheduled_departure_utc < i.departure_date + INTERVAL 1 DAY
    ORDER BY departure.scheduled_departure_utc, departure.id
    LIMIT 1
)
JOIN flight_fare ff ON ff.flight_id = f.id AND ff.cabin_class_id = 1
ORDER BY i.id;
