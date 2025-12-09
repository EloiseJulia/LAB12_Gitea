package com.movies.movieproject.exception;

public class MovieNotFoundException extends MovieException {
    
    public MovieNotFoundException(Long id) {
        super("Movie with id " + id + " not found");
    }
}