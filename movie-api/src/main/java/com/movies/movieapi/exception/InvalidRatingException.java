package com.movies.movieapi.exception;

public class InvalidRatingException extends MovieException {
    public InvalidRatingException(String message) {
        super(message);
    }
}