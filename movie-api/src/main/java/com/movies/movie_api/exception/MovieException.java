package com.movies.movie_api.exception;

public class MovieException extends RuntimeException {
    
    public MovieException(String message) {
        super(message);
    }
    
    public MovieException(String message, Throwable cause) {
        super(message, cause);
    }
}