-- Foreign key constraint already added in V2
-- This migration ensures proper indexing for performance

CREATE INDEX IF NOT EXISTS idx_movie_genre ON movie(genre);
CREATE INDEX IF NOT EXISTS idx_movie_release_year ON movie(release_year);





