package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    // Constructor Injection
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));
        
        List<Rating> ratings = movie.getRatings();
        if (ratings == null || ratings.isEmpty()) {
            return null;
        }

        double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();
        
        // Round to 1 decimal place
        double average = sum / ratings.size();
        return Math.round(average * 10.0) / 10.0;
    }

    private MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = movie.getRatings();
        Double avgRating = null;
        int totalRatings = 0;

        if (ratings != null && !ratings.isEmpty()) {
            totalRatings = ratings.size();
            double sum = ratings.stream().mapToInt(Rating::getStars).sum();
            avgRating = Math.round((sum / totalRatings) * 10.0) / 10.0;
        }

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                avgRating,
                totalRatings
        );
    }
}