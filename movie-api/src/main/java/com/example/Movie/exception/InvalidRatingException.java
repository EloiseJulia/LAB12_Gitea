package com.example.Movie.exception;

public class InvalidRatingException extends MovieException {
    public InvalidRatingException(String message) {
        super(message);
    }
}