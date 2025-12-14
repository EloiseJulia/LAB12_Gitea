package com.movie.service;

import com.movie.dto.AddRatingRequest;
import com.movie.dto.RatingResponse;
import com.movie.exception.MovieNotFoundException;
import com.movie.model.Movie;
import com.movie.model.Rating;
import com.movie.repository.MovieRepository;
import com.movie.repository.RatingRepository;
import lombok.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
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
        logger.info("Adding new rating for movie id: {} by user: {}", 
                   request.getMovieId(), request.getUserName());
        
        Movie movie = findMovieById(request.getMovieId());
        
        Rating rating = new Rating(
            movie,
            request.getUserName(),
            request.getStars(),
            request.getComment()
        );
        
        Rating savedRating = ratingRepository.save(rating);
        logger.info("Rating added successfully with id: {}", savedRating.getId());
        
        return convertToResponse(savedRating);
    }
    
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        logger.info("Getting all ratings for movie id: {}", movieId);
        validateMovieExists(movieId);
        
        List<Rating> ratings = ratingRepository.findByMovieIdOrderByCreatedAtDesc(movieId);
        
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    private Movie findMovieById(@NonNull Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Movie with id {} not found while adding rating", id);
                    return new MovieNotFoundException(id);
                });
    }
    
    private void validateMovieExists(@NonNull Long id) {
        if (!movieRepository.existsById(id)) {
            logger.warn("Attempt to access ratings for non-existent movie with id: {}", id);
            throw new MovieNotFoundException(id);
        }
    }
    
    public RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
            rating.getId(),
            rating.getUserName(),
            rating.getStars(),
            rating.getComment(),
            rating.getCreatedAt(),
            rating.getMovie().getId(),
            rating.getMovie().getTitle()
        );
    }
}