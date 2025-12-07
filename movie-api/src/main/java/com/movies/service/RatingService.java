package com.movies.service;

import com.movies.exception.ResourceNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingService {
    private final RatingRepository ratingRepository;
    private final MovieService movieService;

    public List<Rating> getRatingsByMovieId(Long movieId) {
        return ratingRepository.findByMovieId(movieId);
    }

    @Transactional
    public Rating addRatingToMovie(Long movieId, Rating rating) {
        Movie movie = movieService.getMovieById(movieId);
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }

    public Rating getRatingById(Long id) {
        return ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found with id: " + id));
    }

    @Transactional
    public Rating updateRating(Long id, Rating ratingDetails) {
        Rating rating = getRatingById(id);
        rating.setScore(ratingDetails.getScore());
        rating.setComment(ratingDetails.getComment());
        return ratingRepository.save(rating);
    }

    @Transactional
    public void deleteRating(Long id) {
        Rating rating = getRatingById(id);
        ratingRepository.delete(rating);
    }
}
