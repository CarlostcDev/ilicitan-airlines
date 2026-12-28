CREATE TEMPORARY TABLE seed_route ENGINE=InnoDB AS
WITH distances AS (
    SELECT a.id AS origin_id, b.id AS destination_id,
        CEIL(ST_DISTANCE_SPHERE(POINT(a.longitude, a.latitude), POINT(b.longitude, b.latitude)) / 1000) AS distance_km
    FROM airport a
    JOIN airport b ON a.id < b.id
    WHERE a.status = 'ACTIVE' AND b.status = 'ACTIVE'
), options AS (
    SELECT d.*, m.id AS model_id,
        CEIL((d.distance_km * 60 / m.cruise_speed_kmh + 45) / 5) * 5 AS flight_minutes,
        ROW_NUMBER() OVER (
            PARTITION BY d.origin_id, d.destination_id
            ORDER BY m.range_km, m.capacity, m.id
        ) AS preference
    FROM distances d
    JOIN aircraft_model m ON d.distance_km <= m.range_km * 0.9
        OR m.range_km = (SELECT MAX(range_km) FROM aircraft_model)
), cycles AS (
    SELECT ROW_NUMBER() OVER (ORDER BY origin_id, destination_id) AS route_id,
        origin_id, destination_id, model_id, distance_km, flight_minutes,
        CEIL((flight_minutes + 120) / 1440) AS leg_days
    FROM options
    WHERE preference = 1
)
SELECT *, 9 + SUM(leg_days * 2 * @flights_per_day) OVER (ORDER BY route_id) - leg_days * 2 * @flights_per_day + 1 AS first_aircraft_id,
    420 + MOD(route_id * 37, 84) * 5 AS departure_minute
FROM cycles;

ALTER TABLE seed_route ADD PRIMARY KEY (route_id), ADD UNIQUE KEY uq_seed_route_airports (origin_id, destination_id);