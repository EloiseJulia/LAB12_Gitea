package com.movies.service;

import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {
    private final RatingRepository ratingRepository;

    public RatingService(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    public Rating addRating(Movie movie, Rating rating) {
        if (rating.getScore() == null || rating.getScore() < 0 || rating.getScore() > 10) {
            throw new IllegalArgumentException("Score must be between 0 and 10");
        }
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }

    public List<Rating> findByMovieId(Long movieId) {
        return ratingRepository.findByMovieId(movieId);
    }
}
