package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {
    
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    
    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }
    
    public RatingResponse addRating(AddRatingRequest request) {
        // Validate that movie exists
        Movie movie = movieRepository.findById(request.getMovieId())
            .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));
        
        // Create and save new rating
        Rating rating = new Rating(movie, request.getUserName(), request.getStars(), request.getComment());
        Rating savedRating = ratingRepository.save(rating);
        
        return convertToResponse(savedRating);
    }
    
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        // Validate that movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        return ratings.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    // Helper method to convert Rating entity to RatingResponse DTO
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