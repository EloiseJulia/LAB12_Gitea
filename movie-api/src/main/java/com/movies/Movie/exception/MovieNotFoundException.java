package com.movies.Movie.exception;

public class MovieNotFoundException extends MovieException {
    public MovieNotFoundException(Long movieId) {
        super("Movie with ID " + movieId + " not found");
    }
}