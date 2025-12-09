package com.movies.movieproject.exception;

public class InvalidRatingException extends MovieException {
    
    public InvalidRatingException(String message) {
        super(message);
    }
}