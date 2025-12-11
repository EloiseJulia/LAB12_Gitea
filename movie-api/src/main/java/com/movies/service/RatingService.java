package com.movies.service;

import com.movies.entity.Rating;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private MovieRepository movieRepository;

    public Rating addRating(Long movieId, Rating rating) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException("Movie not found with id: " + movieId);
        }

        if (rating.getScore() == null || rating.getScore() < 0 || rating.getScore() > 5) {
            throw new InvalidRatingException("Rating score must be between 0 and 5");
        }

        rating.setMovieId(movieId);
        return ratingRepository.save(rating);
    }

    public List<Rating> getRatingsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException("Movie not found with id: " + movieId);
        }
        return ratingRepository.findByMovieId(movieId);
    }
}

