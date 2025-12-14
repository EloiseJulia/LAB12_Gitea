package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    public List<MovieResponse> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        return movies.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }
    
    public Double getAverageRating(Long movieId) {
        // Check if movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            return null; // No ratings yet
        }
        
        double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();
        return sum / ratings.size();
    }
    
    private MovieResponse convertToResponse(Movie movie) {
        Double averageRating = calculateAverageRating(movie.getRatings());
        int totalRatings = movie.getRatings().size();
        
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                totalRatings
        );
    }
    
    private Double calculateAverageRating(List<Rating> ratings) {
        if (ratings.isEmpty()) {
            return null;
        }
        
        double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();
        return sum / ratings.size();
    }
}

