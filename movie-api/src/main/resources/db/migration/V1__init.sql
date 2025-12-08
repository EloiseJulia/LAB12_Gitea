DROP TABLE IF EXISTS ratings;
DROP TABLE IF EXISTS movies;

CREATE TABLE movies (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255),
    director VARCHAR(255),
    release_year INT,
    genre VARCHAR(255)
);

CREATE TABLE ratings (
    id BIGSERIAL PRIMARY KEY,
    movie_id BIGINT REFERENCES movies(id),
    user_name VARCHAR(255),
    stars INT,
    comment VARCHAR(500),
    created_at TIMESTAMP
);