package com.movies.service;

import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RatingService {
    private final RatingRepository repository;

    public RatingService(RatingRepository repository) {
        this.repository = repository;
    }

    public Rating addRating(Rating rating) {
        // 逻辑：评分必须在 1 到 5 之间
        if (rating.getStars() < 1 || rating.getStars() > 5) {
            throw new IllegalArgumentException("Stars must be between 1 and 5");
        }
        return repository.save(rating);
    }

    public List<Rating> getRatingsForMovie(Long movieId) {
        return repository.findByMovieId(movieId);
    }
}