-- Flyway Migration V1: Initialize Movie Rating API Schema
-- Author: 2023900899
-- Date: 2025-12-11
-- Description: Creates initial database schema for movies and ratings

-- Create movie table
CREATE TABLE IF NOT EXISTS movie (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    director VARCHAR(255),
    release_year INTEGER,
    genre VARCHAR(255),
    CONSTRAINT movie_title_check CHECK (length(title) > 0)
);

-- Create rating table
CREATE TABLE IF NOT EXISTS rating (
    id BIGSERIAL PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    user_name VARCHAR(255) NOT NULL,
    stars INTEGER NOT NULL,
    comment VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT rating_movie_fk FOREIGN KEY (movie_id) REFERENCES movie(id) ON DELETE CASCADE,
    CONSTRAINT rating_stars_check CHECK (stars >= 1 AND stars <= 5),
    CONSTRAINT rating_username_check CHECK (length(user_name) > 0)
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_rating_movie_id ON rating(movie_id);
CREATE INDEX IF NOT EXISTS idx_movie_genre ON movie(genre);
CREATE INDEX IF NOT EXISTS idx_rating_created_at ON rating(created_at);

-- Insert sample data for testing
INSERT INTO movie (title, director, release_year, genre) VALUES
    ('The Shawshank Redemption', 'Frank Darabont', 1994, 'Drama'),
    ('The Godfather', 'Francis Ford Coppola', 1972, 'Crime'),
    ('Inception', 'Christopher Nolan', 2010, 'Sci-Fi');

INSERT INTO rating (movie_id, user_name, stars, comment) VALUES
    (1, 'Alice', 5, 'Masterpiece! Best movie ever.'),
    (1, 'Bob', 5, 'Incredible storytelling.'),
    (2, 'Charlie', 5, 'Classic mafia film.'),
    (2, 'Diana', 4, 'Great but a bit long.'),
    (3, 'Eve', 5, 'Mind-blowing concept!'),
    (3, 'Frank', 4, 'Complex but rewarding.');

-- Add comments to document schema
COMMENT ON TABLE movie IS 'Stores movie information';
COMMENT ON TABLE rating IS 'Stores user ratings for movies';
COMMENT ON COLUMN rating.stars IS 'Rating from 1 to 5 stars';
COMMENT ON COLUMN rating.created_at IS 'Timestamp when rating was submitted';
