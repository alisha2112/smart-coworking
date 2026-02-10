INSERT INTO users (email, password, full_name, role)
VALUES
    ('admin@test.com', 'admin123', 'Admin User', 'ADMIN'),
    ('user@test.com', 'user123', 'Simple User', 'USER');

INSERT INTO workspaces (name, type, price_per_hour, capacity)
VALUES
    ('Open Space Desk', 'DESK', 50.00, 1),
    ('Meeting Room A', 'MEETING_ROOM', 300.00, 10),
    ('Private Office #1', 'PRIVATE_OFFICE', 150.00, 4);