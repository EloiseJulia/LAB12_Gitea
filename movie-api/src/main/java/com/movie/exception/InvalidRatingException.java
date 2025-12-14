package com.movie.exception;

public class InvalidRatingException extends MovieException {
    
    public InvalidRatingException(String message) {
        super(message);
    }
}