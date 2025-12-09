package com.movies.moviesapi.service;

import com.movies.moviesapi.dto.AddRatingRequest;
import com.movies.moviesapi.dto.RatingResponse;
import com.movies.moviesapi.exception.MovieNotFoundException;
import com.movies.moviesapi.model.Movie;
import com.movies.moviesapi.model.Rating;
import com.movies.moviesapi.repository.MovieRepository;
import com.movies.moviesapi.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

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
        return response;
    }
}