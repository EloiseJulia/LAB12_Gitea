// 文件路径: movie-api/src/main/java/com/movies/dto/AddRatingRequest.java
package com.movies.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor 
@AllArgsConstructor 

public class AddRatingRequest {
    
    @NotNull(message = "Movie ID is required.")
    private Long movieId;
    
    @NotBlank(message = "Username is required.")
    @Size(min = 2, max = 50, message = "Username must be between 2 and 50 characters.")
    private String userName;
    
    @NotNull(message = "Stars rating is required.")
    @Min(value = 1, message = "Rating must be 1 star or more.")
    @Max(value = 5, message = "Rating must be 5 stars or less.")
    private Integer stars; // 1-5 星
    
    @Size(max = 500, message = "Comment cannot exceed 500 characters.")
    private String comment;
}