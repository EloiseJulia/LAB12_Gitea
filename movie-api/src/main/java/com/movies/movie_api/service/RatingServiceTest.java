package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.RatingRepository;
import com.movies.service.exception.InvalidRatingException;
import com.movies.service.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingService {
    private final RatingRepository ratingRepository;
    private final MovieService movieService;

    public Rating createRating(Long movieId, Rating rating) {
        Movie movie = movieService.getMovieById(movieId);
        if (rating.getScore() < 1 || rating.getScore() > 5) {
            throw new InvalidRatingException("Rating score must be between 1 and 5");
        }
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }

    public List<Rating> getRatingsByMovieId(Long movieId) {
        movieService.getMovieById(movieId);
        return ratingRepository.findByMovieId(movieId);
    }

    public void deleteRating(Long ratingId) {
        if (!ratingRepository.existsById(ratingId)) {
            throw new ResourceNotFoundException("Rating not found with id: " + ratingId);
        }
        ratingRepository.deleteById(ratingId);
    }
}