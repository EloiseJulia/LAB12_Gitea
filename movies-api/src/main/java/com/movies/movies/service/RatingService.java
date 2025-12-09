package com.movies.movies.service;

import com.movies.movies.dto.AddRatingRequest;
import com.movies.movies.dto.RatingResponse;
import com.movies.movies.exception.MovieNotFoundException;
import com.movies.movies.model.Movie;
import com.movies.movies.model.Rating;
import com.movies.movies.repository.MovieRepository;
import com.movies.movies.repository.RatingRepository;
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
        Movie movie = findMovieOrThrow(request.getMovieId());

        Rating rating = new Rating(
                movie,
                request.getUserName(),
                request.getStars(),
                request.getComment());
        rating.setCreatedAt(LocalDateTime.now());

        Rating savedRating = ratingRepository.save(rating);
        return convertToResponse(savedRating);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        findMovieOrThrow(movieId);

        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private Movie findMovieOrThrow(Long movieId) {
        return movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));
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
