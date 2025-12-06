package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

// Handles creation and retrieval of ratings tied to a movie.
@Service
public class RatingService {

    // Explicit bounds make business rules easy to spot.
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public RatingService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        Movie movie = findMovieOrThrow(request.getMovieId());
        validateStars(request.getStars());

        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());

        Rating savedRating = ratingRepository.save(rating);
        return convertToResponse(savedRating);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        findMovieOrThrow(movieId);
        return ratingRepository.findByMovieId(movieId).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    // Shared mapper keeps controllers free from entity knowledge.
    public RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
            rating.getId(),
            rating.getUserName(),
            rating.getStars(),
            rating.getComment(),
            rating.getCreatedAt()
        );
    }

    // Lookups always go through this guard to reuse the error message.
    private Movie findMovieOrThrow(Long movieId) {
        return movieRepository.findById(movieId)
            .orElseThrow(() -> new MovieNotFoundException(movieId));
    }

    private void validateStars(Integer stars) {
        if (stars == null || stars < MIN_RATING || stars > MAX_RATING) {
            throw new InvalidRatingException("Stars must be between " + MIN_RATING + " and " + MAX_RATING);
        }
    }
}

