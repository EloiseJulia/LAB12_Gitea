CREATE TABLE IF NOT EXISTS rating (
    id BIGSERIAL PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    user_name VARCHAR(255) NOT NULL,
    stars INTEGER NOT NULL,
    comment TEXT,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_rating_movie FOREIGN KEY (movie_id) REFERENCES movie(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_rating_movie_id ON rating(movie_id);





