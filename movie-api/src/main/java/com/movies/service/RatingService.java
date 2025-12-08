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
        Long movieId = request.getMovieId();
        if (movieId == null) {
            throw new IllegalArgumentException("Movie ID cannot be null");
        }
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        Rating rating = new Rating(
                movie,
                request.getUserName(),
                request.getStars(),
                request.getComment());

        Rating savedRating = ratingRepository.save(rating);
        return convertToResponse(savedRating);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        if (movieId == null) {
            throw new IllegalArgumentException("Movie ID cannot be null");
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