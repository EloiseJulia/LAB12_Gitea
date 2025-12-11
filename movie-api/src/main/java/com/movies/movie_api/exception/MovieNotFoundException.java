// src/main/java/com/movies/exception/MovieNotFoundException.java
package com.movies.movie_api.exception;

public class MovieNotFoundException extends MovieException {
    public MovieNotFoundException(Long id) {
        super("Movie with id " + id + " not found");
    }
}