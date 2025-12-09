package com.movies.service;

import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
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
    
    @Autowired
    private MovieService movieService;
    
    public Rating addRating(Long movieId, Rating rating) {
        Movie movie = movieService.getMovieById(movieId);
        
        // Validate rating
        if (rating.getScore() == null || rating.getScore() < 1 || rating.getScore() > 10) {
            throw new InvalidRatingException("Rating score must be between 1 and 10");
        }
        
        if (rating.getReviewerName() == null || rating.getReviewerName().trim().isEmpty()) {
            throw new InvalidRatingException("Reviewer name cannot be empty");
        }
        
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }
    
    public List<Rating> getRatingsForMovie(Long movieId) {
        movieService.getMovieById(movieId); // Check if movie exists
        return ratingRepository.findByMovieId(movieId);
    }
    
    public List<Rating> getRatingsByReviewer(String reviewerName) {
        if (reviewerName == null || reviewerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Reviewer name cannot be empty");
        }
        
        return ratingRepository.findByReviewerName(reviewerName);
    }
    
    public Rating updateRating(Long ratingId, Rating ratingDetails) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new IllegalArgumentException("Rating not found with id: " + ratingId));
        
        if (ratingDetails.getScore() != null) {
            if (ratingDetails.getScore() < 1 || ratingDetails.getScore() > 10) {
                throw new InvalidRatingException("Rating score must be between 1 and 10");
            }
            rating.setScore(ratingDetails.getScore());
        }
        
        if (ratingDetails.getComment() != null) {
            rating.setComment(ratingDetails.getComment());
        }
        
        return ratingRepository.save(rating);
    }
    
    public void deleteRating(Long ratingId) {
        if (!ratingRepository.existsById(ratingId)) {
            throw new IllegalArgumentException("Rating not found with id: " + ratingId);
        }
        
        ratingRepository.deleteById(ratingId);
    }
}