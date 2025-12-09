package com.movies.movies_api.exception;

public class InvalidRatingException extends MovieException {
    public InvalidRatingException(String message) {
        super(message);
    }
}
