INSERT INTO aircraft (id, aircraft_model_id, registration, serial_number, starlink, status)
SELECT r.first_aircraft_id + n.seq, r.model_id,
    CONCAT('EC-', CHAR(65 + (r.first_aircraft_id + n.seq) DIV 676), CHAR(65 + MOD((r.first_aircraft_id + n.seq) DIV 26, 26)), CHAR(65 + MOD(r.first_aircraft_id + n.seq, 26))),
    CONCAT('SIM-', LPAD(r.first_aircraft_id + n.seq, 6, '0')),
    MOD(r.first_aircraft_id + n.seq, 3) <> 0, 'ACTIVE'
FROM seed_route r
JOIN seq_0_to_59 n ON n.seq < r.leg_days * 2 * @flights_per_day
ORDER BY r.first_aircraft_id, n.seq;

INSERT INTO seat (aircraft_id, cabin_class_id, seat_row, seat_letter)
WITH layout AS (
    SELECT aircraft_model_id, cabin_class_id, seat_count, seat_letters,
        COALESCE(SUM(CEIL(seat_count / CHAR_LENGTH(seat_letters))) OVER (
            PARTITION BY aircraft_model_id ORDER BY cabin_class_id DESC
            ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING
        ), 0) AS prior_rows
    FROM aircraft_model_cabin
)
SELECT a.id, l.cabin_class_id,
    l.prior_rows + n.seq DIV CHAR_LENGTH(l.seat_letters) + 1,
    SUBSTRING(l.seat_letters, MOD(n.seq, CHAR_LENGTH(l.seat_letters)) + 1, 1)
FROM aircraft a
JOIN layout l ON l.aircraft_model_id = a.aircraft_model_id
JOIN seq_0_to_544 n ON n.seq < l.seat_count
ORDER BY a.id, l.prior_rows, n.seq;
