package com.movies.movie_api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.exception.InvalidRatingException;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;

@Service
@Transactional
public class RatingService {
    
    private static final Logger logger = LoggerFactory.getLogger(RatingService.class);
    private static final int MIN_STARS = 1;
    private static final int MAX_STARS = 5;
    
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    
    public RatingService(RatingRepository ratingRepository,
                        MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }
    
    public RatingResponse addRating(AddRatingRequest request) {
        logger.info("Adding rating for movie id: {}", request.getMovieId());
        
        if (request.getStars() < MIN_STARS || request.getStars() > MAX_STARS) {
            throw new InvalidRatingException(
                "Stars must be between " + MIN_STARS + " and " + MAX_STARS
            );
        }
        
        Movie movie = movieRepository.findById(request.getMovieId())
            .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));
        
        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());
        
        Rating savedRating = ratingRepository.save(rating);
        
        logger.info("Rating added successfully with id: {}", savedRating.getId());
        
        return convertToResponse(savedRating);
    }
    
    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        logger.info("Fetching ratings for movie id: {}", movieId);
        
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        return ratingRepository.findByMovieId(movieId).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    private RatingResponse convertToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setUserName(rating.getUserName());
        response.setStars(rating.getStars());
        response.setComment(rating.getComment());
        response.setCreatedAt(rating.getCreatedAt());
        response.setMovieId(rating.getMovie().getId());
        response.setMovieTitle(rating.getMovie().getTitle());
        
        return response;
    }
    
    @Transactional(readOnly = true)
    public long getRatingCount() {
        return ratingRepository.count();
    }
    
    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsByUserName(String userName) {
        return ratingRepository.findByUserName(userName).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
}