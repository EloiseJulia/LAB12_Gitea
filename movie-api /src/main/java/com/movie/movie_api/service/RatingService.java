package com.movie.movie-api.service;

import com.movie.movie-api.entity.Movie;
import com.movie.movie-api.entity.Rating;
import com.movie.movie-api.exception.BadRequestException;
import com.movie.movie-api.exception.ResourceNotFoundException;
import com.movie.movie-api.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class RatingService {
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @Autowired
    private MovieService movieService;
    
    public Rating getRatingById(Long id) {
        return ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rating", "id", id));
    }
    
    public Rating createRating(Long movieId, Rating rating) {
        if (rating.getScore() < 1 || rating.getScore() > 5) {
            throw new BadRequestException("Score must be between 1 and 5");
        }
        
        Movie movie = movieService.getMovieById(movieId);
        rating.setMovie(movie);
        
        return ratingRepository.save(rating);
    }
    
    public Rating updateRating(Long id, Rating ratingDetails) {
        Rating rating = getRatingById(id);
        
        if (ratingDetails.getScore() != null) {
            if (ratingDetails.getScore() < 1 || ratingDetails.getScore() > 5) {
                throw new BadRequestException("Score must be between 1 and 5");
            }
            rating.setScore(ratingDetails.getScore());
        }
        
        if (ratingDetails.getReviewer() != null) {
            rating.setReviewer(ratingDetails.getReviewer());
        }
        
        if (ratingDetails.getComment() != null) {
            rating.setComment(ratingDetails.getComment());
        }
        
        return ratingRepository.save(rating);
    }
    
    public void deleteRating(Long id) {
        Rating rating = getRatingById(id);
        ratingRepository.delete(rating);
    }
    
    public List<Rating> getRatingsByMovieId(Long movieId) {
        Movie movie = movieService.getMovieById(movieId);
        return ratingRepository.findByMovie(movie);
    }
    
    public Double getAverageRatingForMovie(Long movieId) {
        List<Rating> ratings = getRatingsByMovieId(movieId);
        if (ratings.isEmpty()) {
            return 0.0;
        }
        
        return ratings.stream()
                .mapToInt(Rating::getScore)
                .average()
                .orElse(0.0);
    }
}