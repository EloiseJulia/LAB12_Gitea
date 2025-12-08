CREATE TABLE IF NOT EXISTS movies (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(255) NOT NULL,
    director     VARCHAR(255),
    release_year INTEGER,
    genre        VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS ratings (
    id         BIGSERIAL PRIMARY KEY,
    movie_id   BIGINT NOT NULL,
    user_name  VARCHAR(255) NOT NULL,
    stars      INTEGER NOT NULL,
    comment    VARCHAR(1000),
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_ratings_movie
        FOREIGN KEY (movie_id)
        REFERENCES movies(id)
        ON DELETE CASCADE
);