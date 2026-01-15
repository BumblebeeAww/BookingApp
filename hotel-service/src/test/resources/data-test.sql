DELETE FROM booking_locks;
DELETE FROM bookings;
DELETE FROM rooms;
DELETE FROM hotels;

INSERT INTO hotels (id, name, address, city, country, rating) VALUES
(1, 'Test Hotel 1', 'Test Address 1', 'Test City', 'Test Country', 4.5),
(2, 'Test Hotel 2', 'Test Address 2', 'Test City', 'Test Country', 4.0);

INSERT INTO rooms (id, hotel_id, number, available, times_booked) VALUES
(101, 1, '101', true, 5),    -- Часто бронируемая
(102, 1, '102', true, 2),    -- Редко бронируемая
(103, 1, '103', true, 8),    -- Самая часто бронируемая
(104, 1, '104', false, 0),   -- Недоступна
(201, 2, '201', true, 1),    -- Самая редко бронируемая
(202, 2, '202', true, 3);    -- Средняя загруженность

INSERT INTO bookings (id, room_id, start_date, end_date, correlation_id, status) VALUES
(1, 101, '2024-01-20', '2024-01-25', 'test-correlation-1', 'CONFIRMED'),
(2, 102, '2024-02-01', '2024-02-05', 'test-correlation-2', 'CONFIRMED');