package com.movies.movieproject.service;

import com.movies.movieproject.dto.AddRatingRequest;
import com.movies.movieproject.dto.RatingResponse;
import com.movies.movieproject.exception.MovieNotFoundException;
import com.movies.movieproject.model.Movie;
import com.movies.movieproject.model.Rating;
import com.movies.movieproject.repository.MovieRepository;
import com.movies.movieproject.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public RatingService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    public RatingResponse addRating(AddRatingRequest request) {
        // Validate that movie exists
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));
        
        // Create new Rating entity
        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());
        
        // Save rating to repository
        Rating savedRating = ratingRepository.save(rating);
        
        // Convert to RatingResponse DTO
        return convertToResponse(savedRating);
    }
    
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        // Validate that movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        // Get all ratings for this movie from repository
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        
        // Convert each rating to RatingResponse DTO
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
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