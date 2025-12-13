// 文件路径: movie-api/src/main/java/com/movies/dto/RatingResponse.java
package com.movies.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class RatingResponse {
    private Long id;
    private String userName;
    private Integer stars;
    private String comment;
    private LocalDateTime createdAt;
    // 不包含 Movie 实体，避免循环引用
}