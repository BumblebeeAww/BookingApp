INSERT INTO users (id, username, password, role) VALUES
 (1, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYsUi', 'USER'),
 (2, 'user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYsUi', 'USER'),
 (3, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVYsUi', 'ADMIN');

 INSERT INTO bookings (id, user_id, room_id, start_date, end_date, status, created_at, correlation_id) VALUES
 (1, 1, 101, '2024-01-20', '2024-01-25', 'CONFIRMED', '2024-01-15 10:00:00', 'corr-001'),
 (2, 1, 102, '2024-02-01', '2024-02-05', 'CONFIRMED', '2024-01-16 11:00:00', 'corr-002'),
 (3, 2, 103, '2024-01-22', '2024-01-24', 'CANCELLED', '2024-01-17 12:00:00', 'corr-003');;