// src/main/java/com/movies/exception/InvalidRatingException.java
package com.movies.movie_api.exception;

public class InvalidRatingException extends MovieException {
    public InvalidRatingException(String message) {
        super(message);
    }
}