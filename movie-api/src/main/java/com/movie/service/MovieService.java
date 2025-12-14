package com.movie.service;

import com.movie.dto.MovieResponse;
import com.movie.exception.MovieNotFoundException;
import com.movie.model.Movie;
import com.movie.model.Rating;
import com.movie.repository.MovieRepository;
import com.movie.repository.RatingRepository;
import lombok.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    
    private static final Logger logger = LoggerFactory.getLogger(MovieService.class);
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    public List<MovieResponse> getAllMovies() {
        logger.info("Getting all movies");
        List<Movie> movies = movieRepository.findAll();
        
        return movies.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public MovieResponse getMovieById(Long id) {
        logger.info("Getting movie with id: {}", id);
        Movie movie = findMovieById(id);
        return convertToResponse(movie);
    }
    
    public Double getAverageRating(Long movieId) {
        logger.info("Getting average rating for movie id: {}", movieId);
        validateMovieExists(movieId);
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            return null;
        }
        
        double average = ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);
        
        return Math.round(average * 100.0) / 100.0;
    }
    
    private Movie findMovieById(@NonNull Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Movie with id {} not found", id);
                    return new MovieNotFoundException(id);
                });
    }
    
    private void validateMovieExists(@NonNull Long id) {
        if (!movieRepository.existsById(id)) {
            logger.warn("Attempt to access non-existent movie with id: {}", id);
            throw new MovieNotFoundException(id);
        }
    }
    
    public MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        Double averageRating = null;
        Integer totalRatings = ratings.size();
        
        if (!ratings.isEmpty()) {
            double average = ratings.stream()
                    .mapToInt(Rating::getStars)
                    .average()
                    .orElse(0.0);
            averageRating = Math.round(average * 100.0) / 100.0;
        }
        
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
    
    public List<MovieResponse> getMoviesByGenre(String genre) {
        logger.info("Getting movies by genre: {}", genre);
        List<Movie> movies = movieRepository.findByGenre(genre);
        return movies.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<MovieResponse> getMoviesByYear(Integer year) {
        logger.info("Getting movies by year: {}", year);
        List<Movie> movies = movieRepository.findByReleaseYear(year);
        return movies.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
}