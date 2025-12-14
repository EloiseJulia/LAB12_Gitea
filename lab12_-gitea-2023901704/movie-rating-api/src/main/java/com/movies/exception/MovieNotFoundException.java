package com.movies.exception;

public class MovieNotFoundException extends MovieException {

    public MovieNotFoundException(Long movieId) {
        super(String.format("Movie with id %d not found", movieId));
    }
}
