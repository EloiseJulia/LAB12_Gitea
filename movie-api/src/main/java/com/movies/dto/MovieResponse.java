package com.movies.dto;

import lombok.Data;

@Data
public class MovieResponse {
    private Long id;
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;

    private Double averageRating;
    private Integer totalRatings;
}