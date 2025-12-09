package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.exception.MovieNotFoundException;
import com.movies.exception.RatingNotFoundException;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.util.List;

@Service
public class RatingService {
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @Autowired
    private MovieRepository movieRepository;
    
    public List<Rating> getRatingsByMovieId(Long movieId) {
        return ratingRepository.findByMovieId(movieId);
    }
    
    public Rating getRatingById(Long id) {
        return ratingRepository.findById(id)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found with id: " + id));
    }
    
    @Transactional
    public Rating addRatingToMovie(Long movieId, @Valid Rating rating) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + movieId));
        
        if (rating.getScore() < 1 || rating.getScore() > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5");
        }
        
        rating.setMovie(movie);
        movie.addRating(rating);
        return ratingRepository.save(rating);
    }
    
    @Transactional
    public Rating updateRating(Long id, Rating ratingDetails) {
        Rating rating = getRatingById(id);
        
        if (ratingDetails.getScore() != null) {
            if (ratingDetails.getScore() < 1 || ratingDetails.getScore() > 5) {
                throw new IllegalArgumentException("Rating score must be between 1 and 5");
            }
            rating.setScore(ratingDetails.getScore());
        }
        
        if (ratingDetails.getComment() != null) {
            rating.setComment(ratingDetails.getComment());
        }
        
        return ratingRepository.save(rating);
    }
    
    @Transactional
    public void deleteRating(Long id) {
        Rating rating = getRatingById(id);
        ratingRepository.delete(rating);
    }
}
