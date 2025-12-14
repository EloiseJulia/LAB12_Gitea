package com.movies.service;

import com.movies.Movie;
import com.movies.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RatingsService {

    private final MovieRepository movieRepository;

    @Autowired
    public RatingsService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public Movie updateRating(Long movieId, double newRating) {
        if (newRating < 0 || newRating > 10) {
            throw new IllegalArgumentException("Rating must be between 0 and 10");
        }

        Optional<Movie> movieOpt = movieRepository.findById(movieId);
        if (movieOpt.isPresent()) {
            Movie movie = movieOpt.get();
            movie.setRating(newRating);
            return movieRepository.save(movie);
        } else {
            throw new RuntimeException("Movie not found");
        }
    }
}