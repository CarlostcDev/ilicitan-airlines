SET @flights_per_day = 4;

DELIMITER //
BEGIN NOT ATOMIC
    IF @flights_per_day IS NULL OR @flights_per_day NOT BETWEEN 1 AND 10 OR @flights_per_day <> FLOOR(@flights_per_day) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'flights_per_day must be an integer from 1 to 10';
    END IF;
END//
DELIMITER ;

DROP DATABASE IF EXISTS ilicitan_airlines;
CREATE DATABASE ilicitan_airlines CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ilicitan_airlines;
SET NAMES utf8mb4;
SET time_zone = '+00:00';

SOURCE schema/identity/ROLE.sql;
SOURCE schema/identity/USER_ACCOUNT.sql;
SOURCE schema/identity/USER_PASSENGER.sql;
SOURCE schema/identity/USER_PASSENGER_DOCUMENT.sql;
SOURCE schema/identity/AUTH_ACCOUNT.sql;
SOURCE schema/identity/AUTH_SESSION.sql;
SOURCE schema/identity/AUTH_EMAIL_VERIFICATION.sql;
SOURCE schema/identity/RATE_LIMIT.sql;
SOURCE schema/identity/AUTH_PASSWORD_RESET.sql;
SOURCE schema/identity/AUTH_OAUTH_CHALLENGE.sql;
SOURCE schema/location/COUNTRY.sql;
SOURCE schema/location/CITY.sql;
SOURCE schema/location/AIRPORT.sql;
SOURCE schema/aircraft/AIRCRAFT_MODEL.sql;
SOURCE schema/aircraft/AIRCRAFT.sql;
SOURCE schema/aircraft/CABIN_CLASS.sql;
SOURCE schema/aircraft/AIRCRAFT_MODEL_CABIN.sql;
SOURCE schema/aircraft/SEAT.sql;
SOURCE schema/flight/FLIGHT.sql;
SOURCE schema/flight/FLIGHT_FARE.sql;
SOURCE schema/flight/COMMERCIAL_FARE.sql;
SOURCE schema/flight/FLIGHT_SEAT.sql;
SOURCE schema/reservation/RESERVATION.sql;
SOURCE schema/reservation/RESERVATION_FLIGHT.sql;
SOURCE schema/reservation/RESERVATION_PASSENGER.sql;
SOURCE schema/information/TICKET.sql;
SOURCE schema/information/TICKET_VALIDATION.sql;
SOURCE schema/flight/FLIGHT_SEAT_INVENTORY.sql;
SOURCE schema/flight/FLIGHT_SEAT_VALIDATION.sql;
SOURCE schema/information/BAGGAGE_OPTION.sql;
SOURCE schema/information/BAGGAGE.sql;
SOURCE schema/information/API_DATA.sql;
SOURCE schema/information/CHECKIN.sql;
SOURCE schema/information/BOARDING_PASS.sql;
SOURCE schema/payment/BILLING_DATA.sql;
SOURCE schema/payment/PAYMENT.sql;
SOURCE schema/payment/PAYMENT_REFUND.sql;
SOURCE schema/logging/ADMIN_LOG.sql;

SOURCE data/location/location-data.sql;
SOURCE data/aircraft/aircraft-data.sql;
SOURCE data/flight/route-data.sql;
SOURCE data/aircraft/fleet-data.sql;
SOURCE data/flight/flight-data.sql;
SOURCE data/flight/flight-fare-data.sql;
SOURCE data/flight/flight-seat-data.sql;
SOURCE data/flight/commercial-fare-data.sql;
SOURCE data/identity/identity-data.sql;
SOURCE data/reservation/reservation-data.sql;
SOURCE data/information/information-data.sql;
SOURCE data/payment/payment-data.sql;
SOURCE data/logging/logging-data.sql;
