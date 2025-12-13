// 文件路径: movie-api/src/main/java/com/movies/dto/MovieResponse.java
package com.movies.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MovieResponse {
    private Long id;
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;
    private Double averageRating; // 包含计算出的平均分
    private Integer totalRatings;  // 包含总评分数
}