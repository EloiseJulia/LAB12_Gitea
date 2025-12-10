-- Database Initialization Script for Movie Rating API
-- This script creates the database, users, and initial data

-- Create database if it doesn't exist
SELECT 'CREATE DATABASE moviedb'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'moviedb')\gexec

-- Connect to the database
\c moviedb

-- --------------  兼容 PG 15 的用户创建 BEGIN --------------
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'movie_app') THEN
        CREATE USER movie_app WITH PASSWORD '${DB_PASSWORD}';
    END IF;
END
$$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'movie_readonly') THEN
        CREATE USER movie_readonly WITH PASSWORD '${READONLY_PASSWORD}';
    END IF;
END
$$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'movie_migrator') THEN
        CREATE USER movie_migrator WITH PASSWORD '${MIGRATOR_PASSWORD}';
    END IF;
END
$$;
-- --------------  兼容 PG 15 的用户创建 END   --------------

-- Grant privileges
GRANT CONNECT ON DATABASE moviedb TO movie_app;
GRANT CONNECT ON DATABASE moviedb TO movie_readonly;
GRANT CONNECT ON DATABASE moviedb TO movie_migrator;

-- Grant schema privileges
GRANT USAGE ON SCHEMA public TO movie_app;
GRANT USAGE ON SCHEMA public TO movie_readonly;
GRANT ALL PRIVILEGES ON SCHEMA public TO movie_migrator;

-- Create tables（以下与原文件完全一致，仅省略展示，实际保留）
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(120) NOT NULL,
    enabled BOOLEAN DEFAULT true,
    deleted BOOLEAN DEFAULT false,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    version INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(20) UNIQUE NOT NULL,
    description VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id INTEGER NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS movies (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    director VARCHAR(255) NOT NULL,
    release_year INTEGER NOT NULL,
    genre VARCHAR(100),
    deleted BOOLEAN DEFAULT false,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ratings (
    id BIGSERIAL PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    stars INTEGER CHECK (stars >= 1 AND stars <= 5) NOT NULL,
    comment VARCHAR(500),
    deleted BOOLEAN DEFAULT false,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 0,
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE(movie_id, user_id)
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_movies_title ON movies(title);
CREATE INDEX IF NOT EXISTS idx_movies_genre ON movies(genre);
CREATE INDEX IF NOT EXISTS idx_movies_release_year ON movies(release_year);
CREATE INDEX IF NOT EXISTS idx_ratings_movie_id ON ratings(movie_id);
CREATE INDEX IF NOT EXISTS idx_ratings_user_id ON ratings(user_id);
CREATE INDEX IF NOT EXISTS idx_ratings_created_at ON ratings(created_at);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- Create materialized view for frequently accessed movie statistics
CREATE MATERIALIZED VIEW IF NOT EXISTS movie_statistics AS
SELECT 
    m.id AS movie_id,
    m.title,
    m.genre,
    COUNT(r.id) AS total_ratings,
    COALESCE(AVG(r.stars), 0) AS average_rating,
    COUNT(CASE WHEN r.created_at >= NOW() - INTERVAL '7 days' THEN 1 END) AS recent_ratings,
    MIN(r.created_at) AS first_rating_date,
    MAX(r.created_at) AS last_rating_date
FROM movies m
LEFT JOIN ratings r ON m.id = r.movie_id AND NOT r.deleted
WHERE NOT m.deleted
GROUP BY m.id, m.title, m.genre;

CREATE UNIQUE INDEX IF NOT EXISTS idx_movie_statistics_movie_id ON movie_statistics(movie_id);

-- Create view for user activity
CREATE OR REPLACE VIEW user_activity AS
SELECT 
    u.id AS user_id,
    u.username,
    COUNT(r.id) AS total_ratings_given,
    COUNT(DISTINCT r.movie_id) AS unique_movies_rated,
    AVG(r.stars) AS average_user_rating,
    MIN(r.created_at) AS first_rating_date,
    MAX(r.created_at) AS last_rating_date,
    u.last_login
FROM users u
LEFT JOIN ratings r ON u.id = r.user_id AND NOT r.deleted
WHERE NOT u.deleted
GROUP BY u.id, u.username, u.last_login;

-- Create view for trending movies (last 7 days)
CREATE OR REPLACE VIEW trending_movies AS
SELECT 
    m.id,
    m.title,
    m.director,
    m.genre,
    COUNT(r.id) AS rating_count_7days,
    AVG(r.stars) AS average_rating_7days
FROM movies m
JOIN ratings r ON m.id = r.movie_id
WHERE r.created_at >= NOW() - INTERVAL '7 days'
AND NOT m.deleted
AND NOT r.deleted
GROUP BY m.id, m.title, m.director, m.genre
ORDER BY rating_count_7days DESC, average_rating_7days DESC
LIMIT 20;

-- Grant table privileges to application user
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO movie_app;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO movie_readonly;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO movie_migrator;

-- Grant sequence privileges
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO movie_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO movie_migrator;

-- Grant view privileges
GRANT SELECT ON movie_statistics TO movie_app;
GRANT SELECT ON movie_statistics TO movie_readonly;
GRANT SELECT ON user_activity TO movie_app;
GRANT SELECT ON user_activity TO movie_readonly;
GRANT SELECT ON trending_movies TO movie_app;
GRANT SELECT ON trending_movies TO movie_readonly;

-- Create function to update materialized view (can be called periodically)
CREATE OR REPLACE FUNCTION refresh_movie_statistics()
RETURNS VOID AS $$
BEGIN
    REFRESH MATERIALIZED VIEW CONCURRENTLY movie_statistics;
END;
$$ LANGUAGE plpgsql;

-- Create function to soft delete movie
CREATE OR REPLACE FUNCTION soft_delete_movie(movie_id BIGINT, deleted_by BIGINT)
RETURNS VOID AS $$
BEGIN
    UPDATE movies 
    SET deleted = true, 
        deleted_at = NOW(),
        updated_at = NOW(),
        updated_by = deleted_by
    WHERE id = movie_id;
    
    -- Also soft delete related ratings
    UPDATE ratings
    SET deleted = true,
        deleted_at = NOW(),
        updated_at = NOW()
    WHERE movie_id = movie_id;
END;
$$ LANGUAGE plpgsql;

-- Create function to calculate movie statistics
CREATE OR REPLACE FUNCTION calculate_movie_stats(movie_id BIGINT)
RETURNS TABLE(
    total_ratings BIGINT,
    average_rating DECIMAL(3,2),
    five_star_count BIGINT,
    four_star_count BIGINT,
    three_star_count BIGINT,
    two_star_count BIGINT,
    one_star_count BIGINT
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        COUNT(*)::BIGINT AS total_ratings,
        COALESCE(AVG(stars), 0)::DECIMAL(3,2) AS average_rating,
        COUNT(CASE WHEN stars = 5 THEN 1 END)::BIGINT AS five_star_count,
        COUNT(CASE WHEN stars = 4 THEN 1 END)::BIGINT AS four_star_count,
        COUNT(CASE WHEN stars = 3 THEN 1 END)::BIGINT AS three_star_count,
        COUNT(CASE WHEN stars = 2 THEN 1 END)::BIGINT AS two_star_count,
        COUNT(CASE WHEN stars = 1 THEN 1 END)::BIGINT AS one_star_count
    FROM ratings
    WHERE movie_id = movie_id AND NOT deleted;
END;
$$ LANGUAGE plpgsql;

-- Create audit trigger for movies table
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create triggers for updated_at
CREATE TRIGGER update_movies_updated_at
    BEFORE UPDATE ON movies
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ratings_updated_at
    BEFORE UPDATE ON ratings
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_roles_updated_at
    BEFORE UPDATE ON roles
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Insert initial roles
INSERT INTO roles (name, description) VALUES
    ('ROLE_USER', 'Regular user role'),
    ('ROLE_MODERATOR', 'Moderator role'),
    ('ROLE_ADMIN', 'Administrator role')
ON CONFLICT (name) DO NOTHING;

-- Insert sample movies (optional, for development)
INSERT INTO movies (title, director, release_year, genre) VALUES
    ('The Shawshank Redemption', 'Frank Darabont', 1994, 'Drama'),
    ('The Godfather', 'Francis Ford Coppola', 1972, 'Crime'),
    ('The Dark Knight', 'Christopher Nolan', 2008, 'Action'),
    ('Pulp Fiction', 'Quentin Tarantino', 1994, 'Crime'),
    ('Forrest Gump', 'Robert Zemeckis', 1994, 'Drama'),
    ('Inception', 'Christopher Nolan', 2010, 'Sci-Fi'),
    ('The Matrix', 'Lana & Lilly Wachowski', 1999, 'Sci-Fi'),
    ('Goodfellas', 'Martin Scorsese', 1990, 'Crime'),
    ('The Silence of the Lambs', 'Jonathan Demme', 1991, 'Thriller'),
    ('Parasite', 'Bong Joon Ho', 2019, 'Drama'),
    ('Spirited Away', 'Hayao Miyazaki', 2001, 'Animation'),
    ('Interstellar', 'Christopher Nolan', 2014, 'Sci-Fi'),
    ('The Green Mile', 'Frank Darabont', 1999, 'Drama'),
    ('The Prestige', 'Christopher Nolan', 2006, 'Mystery'),
    ('Gladiator', 'Ridley Scott', 2000, 'Action')
ON CONFLICT DO NOTHING;

-- Create admin user (password will be encrypted by application)
-- Note: In production, this should be done through the application
-- For development only:
INSERT INTO users (username, email, password, enabled) VALUES
    ('admin', 'admin@movieapi.com', '${ADMIN_PASSWORD}', true)
ON CONFLICT (username) DO NOTHING;

-- Assign admin role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;

-- Create sample ratings for development
INSERT INTO ratings (movie_id, user_id, stars, comment) VALUES
    (1, (SELECT id FROM users WHERE username = 'admin'), 5, 'Masterpiece!'),
    (2, (SELECT id FROM users WHERE username = 'admin'), 5, 'Iconic'),
    (3, (SELECT id FROM users WHERE username = 'admin'), 4, 'Great performance'),
    (6, (SELECT id FROM users WHERE username = 'admin'), 5, 'Mind-blowing concept'),
    (12, (SELECT id FROM users WHERE username = 'admin'), 5, 'Visual masterpiece')
ON CONFLICT DO NOTHING;

-- Refresh materialized view
SELECT refresh_movie_statistics();

-- Output completion message
\echo ''
\echo '=========================================='
\echo 'Database initialization completed successfully!'
\echo '=========================================='
\echo ''
\echo 'Database: moviedb'
\echo 'Users created:'
\echo '  - movie_app (application user)'
\echo '  - movie_readonly (read-only user)'
\echo '  - movie_migrator (migration user)'
\echo ''
\echo 'Sample data inserted:'
\echo '  - 3 user roles'
\echo '  - 15 movies'
\echo '  - 1 admin user'
\echo '  - 5 sample ratings'
\echo ''
\echo 'Views created:'
\echo '  - movie_statistics (materialized view)'
\echo '  - user_activity'
\echo '  - trending_movies'
\echo ''
\echo 'Functions created:'
\echo '  - refresh_movie_statistics()'
\echo '  - soft_delete_movie()'
\echo '  - calculate_movie_stats()'
\echo '  - update_updated_at_column()'
\echo ''
\echo 'Next steps:'
\echo '1. Run migrations: ./mvnw flyway:migrate'
\echo '2. Start application: ./mvnw spring-boot:run'
\echo '3. Access API: http://localhost:8080'
\echo '4. Access H2 console: http://localhost:8080/h2-console'
\echo '=========================================='