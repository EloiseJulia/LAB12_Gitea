package com.movie.movie_project.service;

import com.movie.movie_project.dto.AddRatingRequest;
import com.movie.movie_project.dto.RatingResponse;
import com.movie.movie_project.exception.MovieNotFoundException;
import com.movie.movie_project.exception.InvalidRatingException;
import com.movie.movie_project.model.Movie;
import com.movie.movie_project.model.Rating;
import com.movie.movie_project.repository.MovieRepository;
import com.movie.movie_project.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        Long movieId = request.getMovieId();
        Objects.requireNonNull(movieId, "movieId must not be null");
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        Integer stars = request.getStars();
        if (stars == null || stars < MIN_RATING || stars > MAX_RATING) {
            throw new InvalidRatingException("stars must be between " + MIN_RATING + " and " + MAX_RATING);
        }

        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());

        Rating saved = ratingRepository.save(rating);
        return convertToResponse(saved);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        Objects.requireNonNull(movieId, "movieId must not be null");
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getUserName(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt());
    }
}
