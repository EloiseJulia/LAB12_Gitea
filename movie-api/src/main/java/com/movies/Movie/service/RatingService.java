package com.movies.Movie.service;

import com.movies.Movie.dto.AddRatingRequest;
import com.movies.Movie.dto.RatingResponse;
import com.movies.Movie.exception.InvalidRatingException;
import com.movies.Movie.exception.MovieNotFoundException;
import com.movies.Movie.model.Movie;
import com.movies.Movie.model.Rating;
import com.movies.Movie.repository.MovieRepository;
import com.movies.Movie.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    @Transactional
    public RatingResponse addRating(Long movieId, AddRatingRequest request) {

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        if (ratingRepository.existsByMovieIdAndUsername(movieId, request.getUsername())) {
            throw new InvalidRatingException("User " + request.getUsername() + " has already rated this movie");
        }

        if (request.getScore() < 1.0 || request.getScore() > 5.0) {
            throw new InvalidRatingException("Score must be between 1.0 and 5.0");
        }

        Rating rating = new Rating();
        rating.setUsername(request.getUsername());
        rating.setScore(request.getScore());
        rating.setComment(request.getComment());
        rating.setMovie(movie);

        Rating savedRating = ratingRepository.save(rating);
        movie.addRating(savedRating);
        movieRepository.save(movie);

        return mapToRatingResponse(savedRating);
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::mapToRatingResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteRating(Long ratingId) {
        ratingRepository.deleteById(ratingId);
    }

    private RatingResponse mapToRatingResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getUsername(),
                rating.getScore(),
                rating.getComment()
        );
    }
}