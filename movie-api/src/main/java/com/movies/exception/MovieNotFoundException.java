package com.movies.exception;

public class MovieNotFoundException extends MovieException {
    public MovieNotFoundException(Long id) {
        super("找不到ID为 " + id + " 的电影");
    }
}