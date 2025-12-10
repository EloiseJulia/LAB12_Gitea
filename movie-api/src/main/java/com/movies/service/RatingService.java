package com.movies.service;

/**
 * RatingService: manages rating CRUD and rating-related queries.
 * This file change is a non-functional documentation-only edit for commit separation.
 */

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.ResourceNotFoundException;
import com.movies.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class RatingService {
    
    private final RatingRepository ratingRepository;
    private final MovieService movieService;
    
    @Autowired
    public RatingService(RatingRepository ratingRepository, MovieService movieService) {
        this.ratingRepository = ratingRepository;
        this.movieService = movieService;
    }
    
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }
    
    public Rating getRatingById(Long id) {
        return ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found with id: " + id));
    }
    
    public Rating createRating(Long movieId, Rating rating) {
        validateRating(rating);
        Movie movie = movieService.getMovieById(movieId);
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }
    
    public Rating updateRating(Long id, Rating ratingDetails) {
        Rating rating = getRatingById(id);
        validateRating(ratingDetails);
        
        rating.setScore(ratingDetails.getScore());
        rating.setReviewerName(ratingDetails.getReviewerName());
        rating.setComment(ratingDetails.getComment());
        
        return ratingRepository.save(rating);
    }
    
    public void deleteRating(Long id) {
        Rating rating = getRatingById(id);
        ratingRepository.delete(rating);
    }
    
    public List<Rating> getRatingsByMovieId(Long movieId) {
        movieService.getMovieById(movieId);
        return ratingRepository.findByMovieId(movieId);
    }
    
    public List<Rating> getRatingsByReviewer(String reviewerName) {
        return ratingRepository.findByReviewerName(reviewerName);
    }
    
    public double getAverageRatingForMovie(Long movieId) {
        List<Rating> ratings = getRatingsByMovieId(movieId);
        if (ratings.isEmpty()) {
            return 0.0;
        }
        return ratings.stream()
                .mapToInt(Rating::getScore)
                .average()
                .orElse(0.0);
    }
    
    private void validateRating(Rating rating) {
        if (rating.getScore() == null) {
            throw new InvalidRatingException("Rating score is required");
        }
        if (rating.getScore() < 1 || rating.getScore() > 5) {
            throw new InvalidRatingException("Rating score must be between 1 and 5");
        }
        if (rating.getReviewerName() == null || rating.getReviewerName().trim().isEmpty()) {
            throw new InvalidRatingException("Reviewer name is required");
        }
    }
}
