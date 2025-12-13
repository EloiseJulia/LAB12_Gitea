package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RatingService {
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    // Constants
    private static final int MIN_STARS = 1;
    private static final int MAX_STARS = 5;
    
    public RatingService(MovieRepository movieRepository, 
                        RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    public RatingResponse addRating(AddRatingRequest request) {
        // Validate movie exists
        Movie movie = movieRepository.findById(request.getMovieId())
            .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));
        
        // Validate stars are within range (also validated by DTO, but double-check)
        if (request.getStars() < MIN_STARS || request.getStars() > MAX_STARS) {
            throw new InvalidRatingException(
                String.format("Stars must be between %d and %d", MIN_STARS, MAX_STARS)
            );
        }
        
        // Create and save rating
        Rating rating = new Rating(
            movie,
            request.getUserName(),
            request.getStars(),
            request.getComment()
        );
        
        rating.setCreatedAt(LocalDateTime.now());
        Rating savedRating = ratingRepository.save(rating);
        
        // Add rating to movie's list
        movie.addRating(savedRating);
        movieRepository.save(movie);
        
        return convertToResponse(savedRating);
    }
    
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        // Validate movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        
        return ratings.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    // Helper method to convert Rating to RatingResponse
    private RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
            rating.getId(),
            rating.getUserName(),
            rating.getStars(),
            rating.getComment(),
            rating.getCreatedAt()
        );
    }
}