// 文件路径: movie-api/src/main/java/com/movies/exception/MovieException.java
package com.movies.exception;

// 继承 RuntimeException 使其成为非检查异常
public class MovieException extends RuntimeException {
    public MovieException(String message) {
        super(message);
    }
}