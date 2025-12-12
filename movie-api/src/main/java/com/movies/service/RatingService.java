package com.movies.service;

import com.movies.entity.Rating;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {
    private final RatingRepository ratingRepository;
    private final MovieService movieService;

    public RatingService(RatingRepository ratingRepository, MovieService movieService) {
        this.ratingRepository = ratingRepository;
        this.movieService = movieService;
    }

    public Rating addRating(Long movieId, Rating rating) {
        // Ensure movie exists first
        movieService.getMovieById(movieId); 
        rating.setMovieId(movieId);
        return ratingRepository.save(rating);
    }

    public List<Rating> getRatingsForMovie(Long movieId) {
        return ratingRepository.findByMovieId(movieId);
    }
}