package com.movies.movie.exception;

public class MovieNotFoundException extends MovieException {
    public MovieNotFoundException(Long id) {
        super("Movie with id " + id + " not found");
    }
}
