package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import java.util.List;

public interface MovieService {
    List<Movie> getAllMovies();

    Movie getMovieById(Long id);

    Movie createMovie(Movie movie);

    Movie updateMovie(Long id, Movie movie);

    void deleteMovie(Long id);

    boolean existsById(Long id);
}