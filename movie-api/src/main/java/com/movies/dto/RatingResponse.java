package com.movies.dto;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RatingResponse {
    private Long id;
    private String userName;
    private Integer stars;
    private String comment;
    private LocalDateTime createdAt;
}
