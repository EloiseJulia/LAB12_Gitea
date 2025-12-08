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
import org.springframework.stereotype.Service;

@Service
public class RatingService {

    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public RatingService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        validateRatingRange(request.getStars());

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
        validateMovieExists(movieId);
        return ratingRepository.findByMovieId(movieId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getUserName(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt()
        );
    }

    private void validateMovieExists(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
    }

    private void validateRatingRange(Integer stars) {
        if (stars == null) {
            throw new InvalidRatingException("Stars rating is required");
        }
        if (stars < MIN_RATING || stars > MAX_RATING) {
            throw new InvalidRatingException("Rating must be between " + MIN_RATING + " and " + MAX_RATING);
        }
    }
}
