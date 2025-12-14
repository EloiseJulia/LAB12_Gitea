package com.movies.Movie.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class MovieResponse {
    private Long id;
    private String title;
    private String genre;
    private int releaseYear;
    private double averageRating;
    private List<RatingResponse> ratings;
}