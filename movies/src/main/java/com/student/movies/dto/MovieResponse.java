package com.student.movies.dto;

import lombok.Data;
import java.util.List;

@Data
public class MovieResponse {
    private Long id;
    private String title;
    private String director;
    private int releaseYear;
    private String genre;
    private Double averageRating;
    private int totalRatings;

    private List<RatingResponse> ratings;
}
