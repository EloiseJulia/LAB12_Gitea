package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MovieService {
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    // Constants
    private static final int MIN_STARS = 1;
    private static final int MAX_STARS = 5;
    
    public MovieService(MovieRepository movieRepository, 
                       RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    public List<MovieResponse> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        return movies.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public MovieResponse getMovieById(Long id) {
        Movie movie = findMovieById(id);
        return convertToResponse(movie);
    }
    
    public Double getAverageRating(Long movieId) {
        Movie movie = findMovieById(movieId);
        List<Rating> ratings = movie.getRatings();
        
        if (ratings.isEmpty()) {
            return null;
        }
        
        double sum = ratings.stream()
            .mapToInt(Rating::getStars)
            .sum();
        
        return sum / ratings.size();
    }
    
    // Helper method to find movie or throw exception
    private Movie findMovieById(Long id) {
        return movieRepository.findById(id)
            .orElseThrow(() -> new MovieNotFoundException(id));
    }
    
    // Helper method to convert Movie to MovieResponse
    private MovieResponse convertToResponse(Movie movie) {
        Double averageRating = null;
        List<Rating> ratings = movie.getRatings();
        int totalRatings = ratings.size();
        
        if (!ratings.isEmpty()) {
            double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();
            averageRating = sum / totalRatings;
        }
        
        return new MovieResponse(
            movie.getId(),
            movie.getTitle(),
            movie.getDirector(),
            movie.getReleaseYear(),
            movie.getGenre(),
            averageRating,
            totalRatings
        );
    }
}