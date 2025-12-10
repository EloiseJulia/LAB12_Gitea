package com.example.movie.service;

import com.example.movie.dto.AddRatingRequest;
import com.example.movie.dto.RatingResponse;
import com.example.movie.exception.MovieNotFoundException;
import com.example.movie.model.Movie;
import com.example.movie.model.Rating;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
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
        
        Rating rating = new Rating(
                movie,
                request.getUserName(),
                request.getStars(),
                request.getComment()
        );
        
        Rating savedRating = ratingRepository.save(rating);
        return convertToResponse(savedRating);
    }
    
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        return ratingRepository.findByMovieId(movieId).stream()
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