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

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    // Constructor injection
    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    /**
     * Add a new rating
     */
    public RatingResponse addRating(AddRatingRequest request) {
        // Verify movie exists
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        // Example business rule validation
        if (request.getStars() == 1 && (request.getComment() == null || request.getComment().trim().isEmpty())) {
            throw new InvalidRatingException("Comment is required for 1-star ratings");
        }

        // Create new Rating entity
        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());

        // Save to repository
        Rating savedRating = ratingRepository.save(rating);

        // Convert to response DTO
        return convertToResponse(savedRating);
    }

    /**
     * Get all ratings by movie ID
     */
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        // Verify movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }

        // Retrieve ratings from repository
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);

        // Convert to response DTO
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert Rating entity to response DTO
     */
    private RatingResponse convertToResponse(Rating rating) {

        return new RatingResponse(
                rating.getId(),
                rating.getUserName(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt());
    }
}