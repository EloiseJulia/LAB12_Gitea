// src/main/java/com/movies/exception/MovieException.java
package com.movies.movie_api.exception;

public class MovieException extends RuntimeException {
    public MovieException(String message) {
        super(message);
    }
}