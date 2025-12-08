package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RatingService {
    
    private static final Logger logger = LoggerFactory.getLogger(RatingService.class);
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public RatingService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    @Transactional
    public RatingResponse addRating(AddRatingRequest request) {
        logger.info("Adding rating for movie id: {} by user: {}", 
                request.getMovieId(), request.getUserName());
        
        // Validate movie exists
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));
        
        // Check if user already rated this movie
        if (ratingRepository.existsByMovieIdAndUserName(
                request.getMovieId(), request.getUserName())) {
            throw new InvalidRatingException(
                "User " + request.getUserName() + " has already rated this movie");
        }
        
        // Create and save rating
        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        
        Rating savedRating = ratingRepository.save(rating);
        logger.info("Rating added successfully with id: {}", savedRating.getId());
        
        return convertToResponse(savedRating);
    }
    
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        logger.info("Fetching ratings for movie id: {}", movieId);
        
        // Validate movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public RatingResponse getRatingById(Long ratingId) {
        logger.info("Fetching rating with id: {}", ratingId);
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new InvalidRatingException(
                    "Rating with id " + ratingId + " not found"));
        return convertToResponse(rating);
    }
    
    @Transactional
    public void deleteRating(Long ratingId) {
        logger.info("Deleting rating with id: {}", ratingId);
        if (!ratingRepository.existsById(ratingId)) {
            throw new InvalidRatingException("Rating not found with id: " + ratingId);
        }
        ratingRepository.deleteById(ratingId);
        logger.info("Rating deleted successfully");
    }
    
    private RatingResponse convertToResponse(Rating rating) {
        return RatingResponse.builder()
                .id(rating.getId())
                .movieId(rating.getMovie().getId())
                .userName(rating.getUserName())
                .stars(rating.getStars())
                .comment(rating.getComment())
                .createdAt(rating.getCreatedAt())
                .build();
    }
}