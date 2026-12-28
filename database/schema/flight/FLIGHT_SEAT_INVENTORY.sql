CREATE VIEW flight_seat_inventory AS
SELECT f.id AS flight_id, s.id AS seat_id, fs.id AS flight_seat_id,
    s.aircraft_id, s.cabin_class_id, s.seat_number, s.seat_row, s.seat_letter,
    COALESCE(fs.status, 'AVAILABLE') AS status,
    COALESCE(fs.extra_price, c.seat_selection_price) AS extra_price,
    t.id IS NOT NULL AS occupied
FROM flight f
JOIN seat s ON s.aircraft_id = f.aircraft_id
JOIN cabin_class c ON c.id = s.cabin_class_id
LEFT JOIN flight_seat fs ON fs.flight_id = f.id AND fs.seat_id = s.id
LEFT JOIN ticket t ON t.active_flight_seat_id = fs.id;
