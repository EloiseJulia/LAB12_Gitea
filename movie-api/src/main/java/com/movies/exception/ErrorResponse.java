// 文件路径: movie-api/src/main/java/com/movies/exception/ErrorResponse.java
package com.movies.exception;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ErrorResponse {
    private final LocalDateTime timestamp;
    private final int status;
    private final String error;
    private final String message;
    private final String path;

    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now(); // 自动设置时间戳
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }
}