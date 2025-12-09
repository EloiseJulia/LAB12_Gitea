package com.movies.movies_api.service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.List;

import org.springframework.stereotype.Service;

import com.movies.movies_api.dto.AddRatingRequest;
import com.movies.movies_api.dto.RatingResponse;
import com.movies.movies_api.exception.InvalidRatingException;
import com.movies.movies_api.exception.MovieNotFoundException;
import com.movies.movies_api.model.Movie;
import com.movies.movies_api.model.Rating;
import com.movies.movies_api.repository.MovieRepository;
import com.movies.movies_api.repository.RatingRepository;

@Service
public class RatingService {
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        if (request.getStars() < 1 || request.getStars() > 5) {
            throw new InvalidRatingException("Rating must be between 1 and 5");
        }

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
        movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        List<Rating> ratings = ratingRepository.findByMovieId(movieId);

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
                rating.getCreatedAt());
    }

    public List<RatingResponse> getAllRatings() {
        List<Rating> ratings = ratingRepository.findAll();

        return ratings.stream()
                .map(rating -> new RatingResponse(
                        rating.getId(),
                        rating.getUserName(),
                        rating.getStars(),
                        rating.getComment(),
                        rating.getCreatedAt()))
                .collect(Collectors.toList());
    }
}
