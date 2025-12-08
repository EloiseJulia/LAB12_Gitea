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
    // Inject Repositories using constructor injection
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    /**
     * Helper method to convert Rating Entity to RatingResponse DTO.
     */
    private RatingResponse convertToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setUserName(rating.getUserName());
        response.setStars(rating.getStars());
        response.setComment(rating.getComment());
        response.setCreatedAt(rating.getCreatedAt());
        return response;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        // 1. Validate that movie exists
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        // 2. Create new Rating entity
        Rating newRating = new Rating();
        newRating.setMovie(movie);
        newRating.setUserName(request.getUserName());
        newRating.setStars(request.getStars());
        newRating.setComment(request.getComment());
        // createdAt is set automatically in the Rating constructor

        // 3. Save rating to repository
        Rating savedRating = ratingRepository.save(newRating);

        // 4. Convert and Return response
        return convertToResponse(savedRating);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        // 1. Validate that movie exists
        movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        // 2. Get all ratings for this movie from repository
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);

        // 3. Convert each rating to RatingResponse DTO and return list
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
}