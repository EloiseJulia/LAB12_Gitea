package com.example.movie.exception;

public class InvalidRatingException extends MovieException {
    
    public InvalidRatingException(String message) {
        super(message);
    }
}