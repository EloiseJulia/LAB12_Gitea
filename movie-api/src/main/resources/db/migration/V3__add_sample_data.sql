-- ============================================
-- Flyway Migration: V3 - Add Sample Data
-- Created: 2024-12-03
-- Description: Inserts sample movies, users, and ratings
-- ============================================

--------------------------------------------------
-- 1. 插入样本用户（密码统一为 password123，BCrypt 加密串）
INSERT INTO users (username, email, password, enabled)
VALUES ('admin',          'admin@movieapi.com',  '$2a$10$2bLC5Tx2HX9rB4qoQ8nBQeW6zL8dK7FjG2HpVqR3NtYwXzCvBmPqDs', true),
       ('john_doe',       'john@example.com',    '$2a$10$2bLC5Tx2HX9rB4qoQ8nBQeW6zL8dK7FjG2HpVqR3NtYwXzCvBmPqDs', true),
       ('jane_smith',     'jane@example.com',    '$2a$10$2bLC5Tx2HX9rB4qoQ8nBQeW6zL8dK7FjG2HpVqR3NtYwXzCvBmPqDs', true),
       ('bob_wilson',     'bob@example.com',     '$2a$10$2bLC5Tx2HX9rB4qoQ8nBQeW6zL8dK7FjG2HpVqR3NtYwXzCvBmPqDs', true)
ON CONFLICT (username) DO NOTHING;

--------------------------------------------------
-- 2. 给 admin 用户授予 ROLE_ADMIN，其余授予 ROLE_USER
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.name = CASE WHEN u.username = 'admin' THEN 'ROLE_ADMIN' ELSE 'ROLE_USER' END
WHERE u.username IN ('admin','john_doe','jane_smith','bob_wilson')
ON CONFLICT DO NOTHING;

--------------------------------------------------
-- 3. 插入样本电影（created_by 固定为 1，即 admin）
INSERT INTO movies (title, director, release_year, genre, created_by)
VALUES ('Inception', 'Christopher Nolan', 2010, 'Sci-Fi', 1),
       ('The Godfather', 'Francis Ford Coppola', 1972, 'Drama', 1),
       ('Parasite', 'Bong Joon Ho', 2019, 'Thriller', 1),
       ('Spirited Away', 'Hayao Miyazaki', 2001, 'Animation', 1),
       ('Amélie', 'Jean-Pierre Jeunet', 2001, 'Romance', 1),
       ('The Shawshank Redemption', 'Frank Darabont', 1994, 'Drama', 1),
       ('The Dark Knight', 'Christopher Nolan', 2008, 'Action', 1),
       ('Pulp Fiction', 'Quentin Tarantino', 1994, 'Crime', 1),
       ('Forrest Gump', 'Robert Zemeckis', 1994, 'Drama', 1),
       ('Fight Club', 'David Fincher', 1999, 'Drama', 1),
       ('The Matrix', 'The Wachowskis', 1999, 'Sci-Fi', 1),
       ('Goodfellas', 'Martin Scorsese', 1990, 'Crime', 1),
       ('Star Wars: Episode V - The Empire Strikes Back', 'Irvin Kershner', 1980, 'Sci-Fi', 1),
       ('The Lord of the Rings: The Return of the King', 'Peter Jackson', 2003, 'Fantasy', 1),
       ('Back to the Future', 'Robert Zemeckis', 1985, 'Adventure', 1),
       ('The Silence of the Lambs', 'Jonathan Demme', 1991, 'Thriller', 1),
       ('Interstellar', 'Christopher Nolan', 2014, 'Sci-Fi', 1),
       ('Gladiator', 'Ridley Scott', 2000, 'Action', 1),
       ('The Departed', 'Martin Scorsese', 2006, 'Crime', 1),
       ('The Prestige', 'Christopher Nolan', 2006, 'Drama', 1)
ON CONFLICT DO NOTHING;

--------------------------------------------------
-- 4. 插入样本评分（用真实列 user_id，而不是 username）
INSERT INTO ratings (movie_id, user_id, stars, comment)
SELECT
    m.id,
    u.id,
    (floor(random() * 5) + 1)::int,
    CASE floor(random() * 10)
        WHEN 0 THEN 'Excellent movie! Highly recommended.'
        WHEN 1 THEN 'One of the best films I''ve ever seen.'
        WHEN 2 THEN 'Great story and acting.'
        WHEN 3 THEN 'Enjoyed it very much.'
        WHEN 4 THEN 'Good but not great.'
        WHEN 5 THEN 'Decent movie.'
        WHEN 6 THEN 'Not my favorite.'
        WHEN 7 THEN 'Disappointing.'
        WHEN 8 THEN 'Waste of time.'
        ELSE NULL
    END
FROM (SELECT id FROM movies ORDER BY random() LIMIT 50) m
CROSS JOIN (SELECT id FROM users WHERE username IN ('john_doe','jane_smith','bob_wilson') ORDER BY random() LIMIT 3) u
ON CONFLICT (movie_id, user_id) DO NOTHING;   -- 利用真实联合唯一键

--------------------------------------------------
-- 5. 让评分分布更“真实”一点（可重复执行，不报错）
UPDATE ratings SET stars = 5 WHERE stars = 5 AND random() < 0.3;
UPDATE ratings SET stars = 4 WHERE stars = 4 AND random() < 0.4;
UPDATE ratings SET stars = 3 WHERE stars = 3 AND random() < 0.5;
UPDATE ratings SET stars = 2 WHERE stars = 2 AND random() < 0.6;
UPDATE ratings SET stars = 1 WHERE stars = 1 AND random() < 0.7;

--------------------------------------------------
-- 6. 物化视图：电影评分统计（不存在则创建）
CREATE MATERIALIZED VIEW IF NOT EXISTS movie_rating_stats AS
SELECT
    movie_id,
    COUNT(*) AS total_ratings,
    AVG(stars) AS average_rating,
    STDDEV(stars) AS rating_stddev,
    MIN(stars) AS min_rating,
    MAX(stars) AS max_rating
FROM ratings
GROUP BY movie_id;

CREATE UNIQUE INDEX IF NOT EXISTS idx_movie_rating_stats_movie_id
ON movie_rating_stats (movie_id);

--------------------------------------------------
-- 7. 自动刷新物化视图的触发器函数（无 deleted 列）
CREATE OR REPLACE FUNCTION refresh_movie_rating_stats()
RETURNS TRIGGER AS $$
BEGIN
    REFRESH MATERIALIZED VIEW CONCURRENTLY movie_rating_stats;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- 触发器：评分表变动后刷新统计
DROP TRIGGER IF EXISTS refresh_movie_rating_stats_trigger ON ratings;
CREATE TRIGGER refresh_movie_rating_stats_trigger
AFTER INSERT OR UPDATE OR DELETE ON ratings
FOR EACH STATEMENT
EXECUTE FUNCTION refresh_movie_rating_stats();