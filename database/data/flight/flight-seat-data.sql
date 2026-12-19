INSERT INTO flight_seat (flight_id, seat_id, status, extra_price)
SELECT f.id, s.id,
    CASE
        WHEN f.id <= 230 AND MOD(s.seat_row, 2) = 1 AND s.seat_letter IN ('B', 'E') THEN 'BLOCKED'
        ELSE 'AVAILABLE'
    END,
    CASE
        WHEN f.id <= 230 THEN 24.99
        WHEN s.cabin_class_id = 1 AND s.seat_letter = 'A' AND s.seat_row IN (15, 30) THEN 24.99 
        ELSE 0
    END
FROM flight f JOIN seat s ON s.aircraft_id = f.aircraft_id;