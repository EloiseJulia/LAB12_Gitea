-- ============================================
-- Flyway Migration: V2 - Add Audit Columns
-- Created: 2024-12-02
-- Description: Adds audit columns to existing tables
-- ============================================

--------------------------------------------------
-- 1. 给 users 表加审计列（仅当列不存在时）
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_name = 'users' AND column_name = 'created_by') THEN
        ALTER TABLE users
            ADD COLUMN created_by BIGINT,
            ADD COLUMN updated_by BIGINT;
        IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'users') THEN
            ALTER TABLE users
                ADD CONSTRAINT fk_users_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
                ADD CONSTRAINT fk_users_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE SET NULL;
        END IF;
    END IF;
END $$;

--------------------------------------------------
-- 2. 给 roles 表加审计列（仅当列不存在时）
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_name = 'roles' AND column_name = 'created_by') THEN
        ALTER TABLE roles
            ADD COLUMN created_by BIGINT,
            ADD COLUMN updated_by BIGINT;
        IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'users') THEN
            ALTER TABLE roles
                ADD CONSTRAINT fk_roles_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
                ADD CONSTRAINT fk_roles_updated_by FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE SET NULL;
        END IF;
    END IF;
END $$;

--------------------------------------------------
-- 3. 全文搜索索引（movies 表真实存在即可）
CREATE INDEX IF NOT EXISTS idx_movies_search
ON movies USING gin(to_tsvector('english', coalesce(title,'') || ' ' || coalesce(director,'') || ' ' || coalesce(genre,'')));

--------------------------------------------------
-- 4. 全文搜索索引（ratings.comment 存在即可）
CREATE INDEX IF NOT EXISTS idx_ratings_comment_search
ON ratings USING gin(to_tsvector('english', coalesce(comment,'')));

--------------------------------------------------
-- 5. 计算电影平均评分的函数（无副作用，可重复创建）
CREATE OR REPLACE FUNCTION calculate_average_rating(movie_id BIGINT)
RETURNS DECIMAL AS $$
DECLARE
    avg_rating DECIMAL;
BEGIN
    SELECT AVG(stars) INTO avg_rating
    FROM ratings
    WHERE ratings.movie_id = movie_id;
    RETURN COALESCE(avg_rating, 0);
END;
$$ LANGUAGE plpgsql;

--------------------------------------------------
-- 6. 电影统计视图（先删物化视图，再删普通视图，再创建）
DROP MATERIALIZED VIEW IF EXISTS movie_statistics CASCADE;
DROP VIEW IF EXISTS movie_statistics CASCADE;
CREATE VIEW movie_statistics AS
SELECT
    m.id,
    m.title,
    COUNT(r.id) AS total_ratings,
    AVG(r.stars) AS average_rating,
    MIN(r.stars) AS min_rating,
    MAX(r.stars) AS max_rating,
    COUNT(CASE
            WHEN r.created_at >= CURRENT_TIMESTAMP - INTERVAL '7 days'
            THEN 1
          END) AS recent_ratings
FROM movies m
LEFT JOIN ratings r ON m.id = r.movie_id
GROUP BY m.id, m.title;

--------------------------------------------------
-- 7. 用户统计视图（同样先删再建）
DROP MATERIALIZED VIEW IF EXISTS user_statistics CASCADE;
DROP VIEW IF EXISTS user_statistics CASCADE;
CREATE VIEW user_statistics AS
SELECT
    u.id,
    u.username,
    COUNT(r.id) AS total_ratings,
    AVG(r.stars) AS average_rating_given,
    MIN(r.created_at) AS first_rating_date,
    MAX(r.created_at) AS last_rating_date
FROM users u
LEFT JOIN ratings r ON u.id = r.user_id
GROUP BY u.id, u.username;