package com.student.movies.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RatingResponse {
    private Long id;
    private String userName;
    private int stars;
    private String comment;
    private LocalDateTime createdAt;
}
