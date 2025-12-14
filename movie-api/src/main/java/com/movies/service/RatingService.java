package com.movies.service;

import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    public Rating createRating(Long movieId, Rating rating) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));
        
        if (rating.getScore() == null) {
            throw new IllegalArgumentException("Rating score is required");
        }
        if (rating.getScore() < 1 || rating.getScore() > 10) {
            throw new IllegalArgumentException("Rating score must be between 1 and 10");
        }
        
        rating.setMovie(movie);
        Rating savedRating = ratingRepository.save(rating);
        movie.getRatings().add(savedRating);
        return savedRating;
    }

    public List<Rating> getRatingsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        return ratingRepository.findByMovieId(movieId);
    }

    public Rating getRatingById(Long id) {
        return ratingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rating with id " + id + " not found"));
    }

    public void deleteRating(Long id) {
        if (!ratingRepository.existsById(id)) {
            throw new IllegalArgumentException("Rating with id " + id + " not found");
        }
        ratingRepository.deleteById(id);
    }

    public Rating updateRating(Long id, Rating ratingDetails) {
        Rating rating = getRatingById(id);
        
        if (ratingDetails.getScore() != null) {
            if (ratingDetails.getScore() < 1 || ratingDetails.getScore() > 10) {
                throw new IllegalArgumentException("Rating score must be between 1 and 10");
            }
            rating.setScore(ratingDetails.getScore());
        }
        if (ratingDetails.getComment() != null) {
            rating.setComment(ratingDetails.getComment());
        }
        
        return ratingRepository.save(rating);
    }
}

