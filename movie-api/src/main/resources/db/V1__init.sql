CREATE TABLE IF NOT EXISTS movies
(
    id            BIGSERIAL PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    director      VARCHAR(255) NOT NULL,
    release_year  INTEGER,
    genre         VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS ratings
(
    id         BIGSERIAL PRIMARY KEY,
    movie_id   BIGINT       NOT NULL REFERENCES movies ON DELETE CASCADE,
    user_name  VARCHAR(255) NOT NULL,
    stars      INTEGER      NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment    VARCHAR(1000),
    created_at TIMESTAMP    NOT NULL DEFAULT NOW
);