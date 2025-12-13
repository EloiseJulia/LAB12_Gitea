// 文件路径: movie-api/src/main/java/com/movies/exception/MovieNotFoundException.java
package com.movies.exception;

public class MovieNotFoundException extends MovieException {
    public MovieNotFoundException(Long id) {
        super("Movie with id " + id + " not found.");
    }
}
// 同样，您需要创建 InvalidRatingException.java