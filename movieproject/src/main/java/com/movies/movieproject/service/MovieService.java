package com.movies.movieproject.service;

import com.movies.movieproject.dto.MovieResponse;
import com.movies.movieproject.exception.MovieNotFoundException;
import com.movies.movieproject.model.Movie;
import com.movies.movieproject.model.Rating;
import com.movies.movieproject.repository.MovieRepository;
import com.movies.movieproject.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    // Constants for rating values
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;
    
    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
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
        // Check if movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        
        // Return null if no ratings yet
        if (ratings.isEmpty()) {
            return null;
        }
        
        // Calculate average of stars
        double sum = ratings.stream()
                .mapToDouble(Rating::getStars)
                .sum();
        return sum / ratings.size();
    }
    
    private MovieResponse convertToResponse(Movie movie) {
        Double averageRating = movie.getAverageRating();
        Integer totalRatings = movie.getRatings().size();
        
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                totalRatings,
                movie.getCreatedAt(),
                movie.getUpdatedAt()
        );
    }
}