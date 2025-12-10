package com.movies.service;

import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RatingService {
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @Autowired
    private MovieRepository movieRepository;

    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }

    public Optional<Rating> getRatingById(Long id) {
        return ratingRepository.findById(id);
    }

    public Rating createRating(Long movieId, Rating rating) {
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new RuntimeException("Movie not found with id: " + movieId));
        
        validateRating(rating);
        
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }

    public Rating updateRating(Long id, Rating ratingDetails) {
        Rating rating = ratingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Rating not found with id: " + id));
        
        validateRating(ratingDetails);
        
        rating.setScore(ratingDetails.getScore());
        rating.setReview(ratingDetails.getReview());
        rating.setReviewerName(ratingDetails.getReviewerName());
        
        return ratingRepository.save(rating);
    }

    public void deleteRating(Long id) {
        Rating rating = ratingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Rating not found with id: " + id));
        ratingRepository.delete(rating);
    }

    public List<Rating> getRatingsByMovieId(Long movieId) {
        movieRepository.findById(movieId)
            .orElseThrow(() -> new RuntimeException("Movie not found with id: " + movieId));
        return ratingRepository.findByMovieId(movieId);
    }

    public List<Rating> getRatingsByReviewer(String reviewerName) {
        return ratingRepository.findByReviewerName(reviewerName);
    }

    public Double getAverageRatingForMovie(Long movieId) {
        movieRepository.findById(movieId)
            .orElseThrow(() -> new RuntimeException("Movie not found with id: " + movieId));
        Double average = ratingRepository.findAverageRatingByMovieId(movieId);
        return average != null ? Math.round(average * 10.0) / 10.0 : 0.0;
    }

    public Long getRatingCountForMovie(Long movieId) {
        movieRepository.findById(movieId)
            .orElseThrow(() -> new RuntimeException("Movie not found with id: " + movieId));
        return ratingRepository.countRatingsByMovieId(movieId);
    }

    public List<Rating> getHighRatedRatings(Integer minScore) {
        if (minScore < 1 || minScore > 10) {
            throw new IllegalArgumentException("Minimum score must be between 1 and 10");
        }
        return ratingRepository.findByMinScore(minScore);
    }

    private void validateRating(Rating rating) {
        if (rating.getScore() == null) {
            throw new IllegalArgumentException("Rating score is required");
        }
        if (rating.getScore() < 1 || rating.getScore() > 10) {
            throw new IllegalArgumentException("Rating score must be between 1 and 10");
        }
        if (rating.getReviewerName() == null || rating.getReviewerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Reviewer name is required");
        }
    }
}
