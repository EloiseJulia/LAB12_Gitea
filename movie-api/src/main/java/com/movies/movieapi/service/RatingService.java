package com.movies.movieapi.service;

import com.movies.movieapi.dto.AddRatingRequest;
import com.movies.movieapi.dto.RatingResponse;
import com.movies.movieapi.exception.InvalidRatingException;
import com.movies.movieapi.exception.MovieNotFoundException;
import com.movies.movieapi.model.Movie;
import com.movies.movieapi.model.Rating;
import com.movies.movieapi.repository.MovieRepository;
import com.movies.movieapi.repository.RatingRepository;
import org.springframework.stereotype.Service;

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

    public RatingResponse addRating(AddRatingRequest request) {
        Long movieId = request.getMovieId();
        if (movieId == null) {
            throw new InvalidRatingException("Movie ID cannot be null");
        }
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());

        Rating savedRating = ratingRepository.save(rating);
        return convertToResponse(savedRating);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        if (movieId == null) {
            throw new InvalidRatingException("Movie ID cannot be null");
        }
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }

        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getUserName(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt());
    }
}
