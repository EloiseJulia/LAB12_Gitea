-- Movie Rating API Database Initialization
-- This script runs when the PostgreSQL container is first created

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_movies_title ON movies(title);
CREATE INDEX IF NOT EXISTS idx_movies_director ON movies(director);
CREATE INDEX IF NOT EXISTS idx_movies_release_year ON movies(release_year);

CREATE INDEX IF NOT EXISTS idx_ratings_movie_id ON ratings(movie_id);
CREATE INDEX IF NOT EXISTS idx_ratings_reviewer_name ON ratings(reviewer_name);
CREATE INDEX IF NOT EXISTS idx_ratings_score ON ratings(score);

-- Insert sample data for development (optional)
-- INSERT INTO movies (title, director, release_year, description) VALUES
--   ('Inception', 'Christopher Nolan', 2010, 'A thief who steals corporate secrets through dream-sharing technology.'),
--   ('The Matrix', 'The Wachowskis', 1999, 'A computer hacker learns about the true nature of reality.'),
--   ('Interstellar', 'Christopher Nolan', 2014, 'A team of explorers travel through a wormhole in space.');
