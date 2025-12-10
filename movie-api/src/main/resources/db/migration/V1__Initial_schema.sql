CREATE TABLE movie (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    director VARCHAR(255),
    release_year INTEGER,
    genre VARCHAR(255)
);

CREATE TABLE rating (
    id BIGSERIAL PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    user_name VARCHAR(255) NOT NULL,
    stars INTEGER NOT NULL,
    comment TEXT,
    created_at TIMESTAMP,
    CONSTRAINT fk_movie
        FOREIGN KEY(movie_id) 
        REFERENCES movie(id)
);
