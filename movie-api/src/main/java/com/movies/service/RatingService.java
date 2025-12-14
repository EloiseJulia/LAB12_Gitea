package com.movies.service;

import org.springframework.stereotype.Service;
import com.movies.repository.RatingRepository;
import com.movies.repository.MovieRepository;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.exception.InvalidRatingException;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Collectors;

@Service
public class RatingService {
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    @Transactional
    public RatingResponse addRating(AddRatingRequest request) {
        if (request == null) {
            throw new InvalidRatingException("Request body is required");
        }
        if (request.getUserName() == null || request.getUserName().trim().isEmpty()) {
            throw new InvalidRatingException("userName is required");
        }
        Movie movie = movieRepository.findById(request.getMovieId()).orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));
        Integer stars = request.getStars();
        if (stars == null) {
            throw new InvalidRatingException("stars is required");
        }
        if (stars < MIN_RATING || stars > MAX_RATING) {
            throw new InvalidRatingException("stars must be between 1 and 5");
        }
        Rating rating = new Rating(movie, request.getUserName().trim(), stars, request.getComment());
        rating = ratingRepository.save(rating);
        return convertToResponse(rating);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        movieRepository.findById(movieId).orElseThrow(() -> new MovieNotFoundException(movieId));
        return ratingRepository.findByMovieId(movieId).stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(rating.getId(), rating.getUserName(), rating.getStars(), rating.getComment(), rating.getCreatedAt());
    }
}
