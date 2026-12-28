INSERT INTO aircraft_model (id, manufacturer, model, capacity, range_km, cruise_speed_kmh) VALUES
(1, 'Airbus', 'A321XLR', 220, 8700, 830),
(2, 'Airbus', 'A321neo', 244, 7400, 830),
(3, 'Airbus', 'A350-900', 340, 15750, 903),
(4, 'Airbus', 'A350-900ULR', 161, 18000, 903),
(5, 'Airbus', 'A350-1000', 390, 16100, 903),
(6, 'Airbus', 'A380-800', 545, 14800, 903),
(7, 'Boeing', '787-8', 240, 14820, 903),
(8, 'Boeing', '787-9', 290, 15370, 903),
(9, 'Boeing', '787-10', 340, 13890, 903);

INSERT INTO cabin_class (id, code, name, seat_selection_price) VALUES
(1, 'ECONOMY', 'Economy', 19.99),
(2, 'PREMIUM', 'Premium', 39.99),
(3, 'BUSINESS', 'Business', 199.99),
(4, 'FIRST', 'First', 499.99);

INSERT INTO aircraft (id, aircraft_model_id, registration, serial_number, starlink, status) VALUES
(1, 1, 'EC-MXY', '44721', TRUE, 'ACTIVE'),
(2, 2, 'EC-NAB', '52184', TRUE, 'ACTIVE'),
(3, 3, 'EC-OCA', '11234', FALSE, 'ACTIVE'),
(4, 4, 'EC-MXX', '61432', TRUE, 'ACTIVE'),
(5, 5, 'EC-NCD', '10987', TRUE, 'ACTIVE'),
(6, 6, 'EC-MXZ', '8321', FALSE, 'ACTIVE'),
(7, 7, 'EC-NDE', '12045', TRUE, 'MAINTENANCE'),
(8, 8, 'EC-NFG', '12345', FALSE, 'ACTIVE'),
(9, 9, 'EC-NHI', '13021', FALSE, 'INACTIVE');

INSERT INTO aircraft_model_cabin (aircraft_model_id, cabin_class_id, seat_count, seat_letters)
SELECT m.id, c.id,
    CASE c.id
        WHEN 1 THEN m.capacity - l.premium - l.business - l.first_class
        WHEN 2 THEN l.premium
        WHEN 3 THEN l.business
        WHEN 4 THEN l.first_class
    END,
    CASE c.id
        WHEN 1 THEN l.economy_letters
        WHEN 2 THEN l.premium_letters
        WHEN 3 THEN l.business_letters
        ELSE l.first_letters
    END
FROM aircraft_model m
JOIN (
    SELECT 1 AS model_id, 24 AS premium, 16 AS business, 4 AS first_class, 'ABCDEF' AS economy_letters, 'ACDF' AS premium_letters, 'AF' AS business_letters, 'AF' AS first_letters
    UNION ALL SELECT 2, 28, 16, 4, 'ABCDEF', 'ACDF', 'AF', 'AF'
    UNION ALL SELECT 3, 32, 32, 8, 'ABCDEFGHJ', 'ACDEFGHJ', 'ADGJ', 'AJ'
    UNION ALL SELECT 4, 24, 40, 4, 'ABCDEFGHJ', 'ACDEFGHJ', 'ADGJ', 'AJ'
    UNION ALL SELECT 5, 40, 40, 8, 'ABCDEFGHJ', 'ACDEFGHJ', 'ADGJ', 'AJ'
    UNION ALL SELECT 6, 48, 64, 12, 'ABCDEFGHJK', 'ACDEFGHJ', 'ADGK', 'AK'
    UNION ALL SELECT 7, 24, 24, 4, 'ABCDEFGHJ', 'ACDEFGHJ', 'ADGJ', 'AJ'
    UNION ALL SELECT 8, 32, 32, 4, 'ABCDEFGHJ', 'ACDEFGHJ', 'ADGJ', 'AJ'
    UNION ALL SELECT 9, 40, 40, 8, 'ABCDEFGHJ', 'ACDEFGHJ', 'ADGJ', 'AJ'
) l ON l.model_id = m.id
CROSS JOIN cabin_class c;
