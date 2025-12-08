package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RatingService {
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public RatingService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    
    public RatingResponse addRating(AddRatingRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));
        
        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());
        
        Rating savedRating = ratingRepository.save(rating);
        return convertToResponse(savedRating);
    }
    
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    private RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
            rating.getId(),
            rating.getUserName(),
            rating.getStars(),
            rating.getComment(),
            rating.getCreatedAt()
        );
    }
}