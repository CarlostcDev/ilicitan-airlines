DELIMITER //

CREATE PROCEDURE materialize_flight_seat(
    IN p_flight_id BIGINT UNSIGNED,
    IN p_seat_id BIGINT UNSIGNED,
    OUT p_flight_seat_id BIGINT UNSIGNED
)
BEGIN
    DECLARE v_aircraft_id BIGINT UNSIGNED DEFAULT NULL;
    DECLARE v_status VARCHAR(20);
    SELECT f.aircraft_id INTO v_aircraft_id
    FROM flight f
    JOIN seat s ON s.aircraft_id = f.aircraft_id AND s.id = p_seat_id
    WHERE f.id = p_flight_id AND f.status IN ('SCHEDULED', 'BOARDING', 'DELAYED')
    LOCK IN SHARE MODE;

    IF v_aircraft_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Seat does not belong to an available flight';
    END IF;

    INSERT INTO flight_seat (flight_id, seat_id, aircraft_id)
    VALUES (p_flight_id, p_seat_id, v_aircraft_id)
    ON DUPLICATE KEY UPDATE id = id;

    SELECT id, status INTO p_flight_seat_id, v_status
    FROM flight_seat
    WHERE flight_id = p_flight_id AND seat_id = p_seat_id
    FOR UPDATE;

    IF v_status = 'BLOCKED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Seat is blocked';
    END IF;
END//

CREATE TRIGGER trg_flight_seat_validate_update
BEFORE UPDATE ON flight_seat
FOR EACH ROW
BEGIN
    DECLARE v_active_ticket BIGINT UNSIGNED DEFAULT NULL;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_active_ticket = NULL;

    IF NEW.flight_id <> OLD.flight_id OR NEW.seat_id <> OLD.seat_id OR NEW.aircraft_id <> OLD.aircraft_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Flight seat identity cannot be changed';
    END IF;

    IF NEW.status = 'BLOCKED' AND OLD.status <> 'BLOCKED' THEN
        SELECT id INTO v_active_ticket
        FROM ticket
        WHERE active_flight_seat_id = OLD.id
        FOR UPDATE;

        IF v_active_ticket IS NOT NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'An occupied seat cannot be blocked';
        END IF;
    END IF;
END//

DELIMITER ;
