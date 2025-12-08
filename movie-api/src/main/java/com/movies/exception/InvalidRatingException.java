package com.movies.exception;

public class InvalidRatingException extends RuntimeException {
    
    public InvalidRatingException(String message) {
        super(message);
    }
}

