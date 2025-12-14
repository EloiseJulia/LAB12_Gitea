package com.movies.Movie.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RatingResponse {
    private Long id;
    private String username;
    private double score;
    private String comment;
}