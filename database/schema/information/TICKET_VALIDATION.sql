DELIMITER //

CREATE PROCEDURE validate_ticket(
    IN p_segment_id BIGINT UNSIGNED,
    IN p_passenger_id BIGINT UNSIGNED,
    IN p_seat_id BIGINT UNSIGNED,
    IN p_status VARCHAR(20),
    IN p_seat_price DECIMAL(10,2) UNSIGNED
)
BEGIN
    DECLARE v_valid_seat BIGINT UNSIGNED DEFAULT NULL;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_valid_seat = NULL;

    IF NOT EXISTS (
        SELECT 1 FROM reservation_flight rf
        JOIN reservation_passenger rp ON rp.reservation_id = rf.reservation_id
        WHERE rf.id = p_segment_id AND rp.id = p_passenger_id
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Passenger does not belong to the segment reservation';
    END IF;

    IF p_seat_id IS NOT NULL AND p_status <> 'CANCELLED' THEN
        SELECT fs.id INTO v_valid_seat
        FROM reservation_flight rf
        JOIN flight_fare ff ON ff.id = rf.flight_fare_id
        JOIN flight_seat fs ON fs.flight_id = rf.flight_id AND fs.id = p_seat_id
        JOIN seat s ON s.id = fs.seat_id AND s.cabin_class_id = ff.cabin_class_id
        JOIN flight f ON f.id = rf.flight_id AND f.aircraft_id = s.aircraft_id
        WHERE rf.id = p_segment_id AND fs.status = 'AVAILABLE'
        LOCK IN SHARE MODE;

        IF v_valid_seat IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Seat is unavailable or does not belong to the flight cabin';
        END IF;
    END IF;

    IF p_status <> 'CANCELLED' AND p_seat_price > 0 AND EXISTS (
        SELECT 1 FROM reservation_flight rf
        JOIN commercial_fare cf ON cf.id = rf.commercial_fare_id
        WHERE rf.id = p_segment_id AND cf.free_seat_selection
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Seat selection is included in the commercial fare';
    END IF;
END//

CREATE TRIGGER trg_ticket_validate_insert
BEFORE INSERT ON ticket
FOR EACH ROW
BEGIN
    CALL validate_ticket(NEW.reservation_flight_id, NEW.reservation_passenger_id, NEW.flight_seat_id, NEW.status, NEW.seat_selection_price);
END//

CREATE TRIGGER trg_ticket_validate_update
BEFORE UPDATE ON ticket
FOR EACH ROW
BEGIN
    CALL validate_ticket(NEW.reservation_flight_id, NEW.reservation_passenger_id, NEW.flight_seat_id, NEW.status, NEW.seat_selection_price);
END//

DELIMITER ;
