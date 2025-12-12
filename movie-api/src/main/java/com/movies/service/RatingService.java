package com.movies.service;

import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RatingService {
    @Autowired
    private RatingRepository repository;

    public Rating addRating(Rating rating) {
        if (rating.getScore() < 0 || rating.getScore() > 10) {
            throw new IllegalArgumentException("Score must be between 0 and 10");
        }
        return repository.save(rating);
    }

    public List<Rating> getRatingsByMovie(Long movieId) {
        return repository.findByMovieId(movieId);
    }
}
