INSERT INTO flight_seat (flight_id, seat_id, status, extra_price)
SELECT f.id, s.id,
    CASE
        WHEN f.id <= 230 AND MOD(s.seat_row, 2) = 1 AND s.seat_letter IN ('B', 'E') THEN 'BLOCKED'
        ELSE 'AVAILABLE'
    END,
    CASE s.cabin_class_id
        WHEN 1 THEN 19.99
        WHEN 2 THEN 39.99
        WHEN 3 THEN 199.99
        WHEN 4 THEN 499.99
    END
FROM flight f JOIN seat s ON s.aircraft_id = f.aircraft_id;