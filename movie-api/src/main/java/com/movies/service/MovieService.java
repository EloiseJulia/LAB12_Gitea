package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;

import java.util.List;

public interface MovieService {

    List<Movie> getAllMovies();

    Movie addMovie(Movie movie);

    Rating addRating(Long movieId, Rating rating);
}
