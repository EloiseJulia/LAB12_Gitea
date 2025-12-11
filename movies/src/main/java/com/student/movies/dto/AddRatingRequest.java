package com.student.movies.dto;

import lombok.Data;

@Data
public class AddRatingRequest {
    private Long movieId;
    private String userName;
    private int stars;
    private String comment;
}
