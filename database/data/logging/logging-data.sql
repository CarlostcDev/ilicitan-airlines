INSERT INTO admin_log (id, admin_user_id, action, entity_type, entity_id, details) VALUES
(1, 1, 'USER_ACCOUNT_UPDATED', 'USER_ACCOUNT', 3, '{"email": "elena.torres@ilicitan-airlines.com", "changes": {"status": "ACTIVE"}}'),
(2, 1, 'USER_ACCOUNT_SUSPENDED', 'USER_ACCOUNT', 4, '{"email": "david.navarro@ilicitan-airlines.com", "reason": "Administrative review"}'),
(3, 2, 'USER_ACCOUNT_UPDATED', 'USER_ACCOUNT', 1, '{"email": "lucia.fernandez@ilicitan-airlines.com", "changes": {"phone": "+34600111222"}}'),
(4, 2, 'USER_ACCOUNT_REACTIVATED', 'USER_ACCOUNT', 4, '{"email": "david.navarro@ilicitan-airlines.com", "previousStatus": "SUSPENDED", "newStatus": "ACTIVE"}');

INSERT INTO admin_log (admin_user_id, action, entity_type, entity_id, details)
SELECT 3, 'FLIGHT_CREATED', 'FLIGHT', id, JSON_OBJECT('flightIata', flight_iata, 'originAirportId', origin_airport_id, 'destinationAirportId', destination_airport_id)
FROM flight WHERE id = 1
UNION ALL
SELECT 3, 'FLIGHT_FARE_UPDATED', 'FLIGHT_FARE', id, JSON_OBJECT('flightId', flight_id, 'cabinClassId', cabin_class_id, 'newPrice', base_price, 'currency', 'EUR')
FROM flight_fare WHERE id = 1
UNION ALL
SELECT 4, 'AIRCRAFT_STATUS_UPDATED', 'AIRCRAFT', id, JSON_OBJECT('registration', registration, 'newStatus', status)
FROM aircraft WHERE id = 3
UNION ALL
SELECT 4, 'BAGGAGE_OPTION_UPDATED', 'BAGGAGE_OPTION', id, JSON_OBJECT('name', name, 'newPrice', price_amount, 'currency', 'EUR')
FROM baggage_option WHERE id = 3
UNION ALL
SELECT 5, 'RESERVATION_REVIEWED', 'RESERVATION', id, JSON_OBJECT('bookingReference', booking_reference, 'status', status, 'reviewResult', 'Approved')
FROM reservation WHERE id = 1
UNION ALL
SELECT 5, 'PAYMENT_REFUND_REVIEWED', 'PAYMENT', id, JSON_OBJECT('transactionReference', transaction_reference, 'amount', amount, 'currency', 'EUR', 'status', status)
FROM payment WHERE id = 4;
