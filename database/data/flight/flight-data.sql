INSERT INTO flight (id, flight_number, origin_airport_id, destination_airport_id, aircraft_id, scheduled_departure_utc, scheduled_arrival_utc, status, created_at, updated_at)
WITH schedule AS (
    SELECT r.*, d.seq AS day_index, direction.seq AS direction, slot.seq AS slot,
        TIMESTAMPADD(MINUTE, 420 + MOD((r.departure_minute - 420) DIV 5 + slot.seq * (84 DIV @flights_per_day), 84) * 5,
            TIMESTAMPADD(DAY, d.seq, '2027-06-01 00:00:00')) AS departure_utc
    FROM seed_route r
    CROSS JOIN seq_0_to_29 d
    CROSS JOIN seq_0_to_1 direction
    JOIN seq_0_to_9 slot ON slot.seq < @flights_per_day
)
SELECT ROW_NUMBER() OVER (ORDER BY day_index, route_id, direction, slot),
    CASE
        WHEN MOD(((route_id - 1) * 2 + direction) * @flights_per_day + slot, 9999) + 1 <= 999
        THEN LPAD(MOD(((route_id - 1) * 2 + direction) * @flights_per_day + slot, 9999) + 1, 3, '0')
        ELSE CAST(MOD(((route_id - 1) * 2 + direction) * @flights_per_day + slot, 9999) + 1 AS CHAR)
    END,
    IF(direction = 0, origin_id, destination_id),
    IF(direction = 0, destination_id, origin_id),
    first_aircraft_id + slot * leg_days * 2 + MOD(day_index + IF(direction = 0, 0, leg_days), leg_days * 2),
    departure_utc, TIMESTAMPADD(MINUTE, flight_minutes, departure_utc),
    'SCHEDULED', '2026-10-01 00:00:00', '2026-10-01 00:00:00'
FROM schedule
ORDER BY day_index, route_id, direction, slot;