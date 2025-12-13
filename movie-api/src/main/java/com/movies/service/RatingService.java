package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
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
    
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    
    @Autowired
    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }
    
    public List<Rating> getRatingsByMovieId(Long movieId) {
        return ratingRepository.findByMovieId(movieId);
    }
    
    public Rating createRating(Long movieId, Rating rating) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found with id: " + movieId));
        
        if (rating.getScore() == null) {
            throw new IllegalArgumentException("Rating score cannot be null");
        }
        if (rating.getScore() < 1 || rating.getScore() > 10) {
            throw new IllegalArgumentException("Rating score must be between 1 and 10");
        }
        if (rating.getReviewerName() == null || rating.getReviewerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Reviewer name cannot be empty");
        }
        
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }
    
    public Optional<Rating> getRatingById(Long id) {
        return ratingRepository.findById(id);
    }
    
    public Rating updateRating(Long id, Rating ratingDetails) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rating not found with id: " + id));
        
        if (ratingDetails.getScore() != null) {
            if (ratingDetails.getScore() < 1 || ratingDetails.getScore() > 10) {
                throw new IllegalArgumentException("Rating score must be between 1 and 10");
            }
            rating.setScore(ratingDetails.getScore());
        }
        if (ratingDetails.getComment() != null) {
            rating.setComment(ratingDetails.getComment());
        }
        if (ratingDetails.getReviewerName() != null && !ratingDetails.getReviewerName().trim().isEmpty()) {
            rating.setReviewerName(ratingDetails.getReviewerName());
        }
        
        return ratingRepository.save(rating);
    }
    
    public void deleteRating(Long id) {
        if (!ratingRepository.existsById(id)) {
            throw new IllegalArgumentException("Rating not found with id: " + id);
        }
        ratingRepository.deleteById(id);
    }
}

