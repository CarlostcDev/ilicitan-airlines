INSERT INTO flight_seat (flight_id, seat_id, aircraft_id, status)
SELECT f.id, s.id, f.aircraft_id, 'BLOCKED'
FROM flight f
JOIN seat s ON s.aircraft_id = f.aircraft_id
WHERE f.id <= 230 AND MOD(s.seat_row, 2) = 1 AND s.seat_letter IN ('B', 'E')
ORDER BY f.id, s.id;
