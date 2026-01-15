INSERT INTO hotels (id, name, address, city, country, rating) VALUES
(1, 'Grand Hotel', '123 Main St', 'New York', 'USA', 4.5),
(2, 'Seaside Resort', '456 Beach Rd', 'Miami', 'USA', 4.7),
(3, 'Mountain Lodge', '789 Mountain Dr', 'Denver', 'USA', 4.3);

INSERT INTO Room (id, hotel_id, number, available, times_booked) VALUES
(1, 1, '101', true, 5),   -- Часто бронируемая
(2, 1, '102', true, 2),   -- Редко бронируемая
(3, 1, '103', true, 3),   -- Средняя загруженность
(4, 1, '104', false, 0),  -- Недоступна
(5, 2, '201', true, 1),   -- Самая редко бронируемая
(6, 2, '202', true, 4),   -- Часто бронируемая
(7, 3, '301', true, 0);   -- Никогда не бронировалась