package com.movies.exception;

// Base exception for the application
public class MovieException extends RuntimeException {
    public MovieException(String message) {
        super(message);
    }
}