package com.movies.dto;

import java.util.List;

public class MovieDetailsResponse {
    private MovieResponse movie;
    private List<RatingResponse> ratings;

    public MovieDetailsResponse() {
    }

    public MovieDetailsResponse(MovieResponse movie, List<RatingResponse> ratings) {
        this.movie = movie;
        this.ratings = ratings;
    }

    public MovieResponse getMovie() {
        return movie;
    }

    public void setMovie(MovieResponse movie) {
        this.movie = movie;
    }

    public List<RatingResponse> getRatings() {
        return ratings;
    }

    public void setRatings(List<RatingResponse> ratings) {
        this.ratings = ratings;
    }
}
