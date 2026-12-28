INSERT INTO flight_fare (flight_id, cabin_class_id, base_price)
WITH economy AS (
    SELECT f.id AS flight_id,
        ROUND((49 + r.distance_km * 0.055 + MOD(r.route_id * 17 + DAY(f.scheduled_departure_utc) * 11, 55)) / 5, 0) * 5 - 0.01 AS base_price
    FROM flight f
    JOIN seed_route r ON r.origin_id = LEAST(f.origin_airport_id, f.destination_airport_id)
        AND r.destination_id = GREATEST(f.origin_airport_id, f.destination_airport_id)
)
SELECT e.flight_id, c.id, ROUND(e.base_price * c.multiplier, 2)
FROM economy e
CROSS JOIN (
    SELECT 1 AS id, 1.00 AS multiplier
    UNION ALL SELECT 2, 1.85
    UNION ALL SELECT 3, 4.20
    UNION ALL SELECT 4, 6.80
) c
ORDER BY e.flight_id, c.id;

DROP TEMPORARY TABLE seed_route;