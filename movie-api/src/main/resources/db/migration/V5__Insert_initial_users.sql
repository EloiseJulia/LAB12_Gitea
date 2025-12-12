-- V5: Insert initial users (passwords are BCrypt encoded)
-- Password for all users is: password123
INSERT INTO users (username, password, role) VALUES
    ('admin', '$2a$10$XyE9PjQKNqaWqLruB2Ui9OqiWA8LKcgrwY57CI6omB9eKh0CUA27K', 'ADMIN'),
    ('alice', '$2a$10$XyE9PjQKNqaWqLruB2Ui9OqiWA8LKcgrwY57CI6omB9eKh0CUA27K', 'USER'),
    ('bob', '$2a$10$XyE9PjQKNqaWqLruB2Ui9OqiWA8LKcgrwY57CI6omB9eKh0CUA27K', 'USER'),
    ('charlie', '$2a$10$XyE9PjQKNqaWqLruB2Ui9OqiWA8LKcgrwY57CI6omB9eKh0CUA27K', 'USER');
