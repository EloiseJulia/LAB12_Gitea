package com.movies.movie_api.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;

@Service
@Transactional
public class MovieService {
    
    private static final Logger logger = LoggerFactory.getLogger(MovieService.class);
    private static final int MIN_STARS = 1;
    private static final int MAX_STARS = 5;
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {
        logger.info("Fetching all movies");
        
        return movieRepository.findAll().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        logger.info("Fetching movie with id: {}", id);
        
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new MovieNotFoundException(id));
        
        return convertToResponse(movie);
    }
    
    @Transactional(readOnly = true)
    public Double getAverageRating(Long movieId) {
        logger.info("Calculating average rating for movie id: {}", movieId);
        
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        Double average = ratingRepository.findAverageRatingByMovieId(movieId);
        
        if (average == null || average == 0) {
            Integer count = ratingRepository.countRatingsByMovieId(movieId);
            return count > 0 ? average : null;
        }
        
        return average;
    }
    
    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse response = new MovieResponse();
        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDirector(movie.getDirector());
        response.setReleaseYear(movie.getReleaseYear());
        response.setGenre(movie.getGenre());
        
        Double averageRating = ratingRepository.findAverageRatingByMovieId(movie.getId());
        Integer totalRatings = ratingRepository.countRatingsByMovieId(movie.getId());
        
        if (averageRating != null && averageRating > 0 && totalRatings > 0) {
            response.setAverageRating(Math.round(averageRating * 10.0) / 10.0);
            response.setTotalRatings(totalRatings);
        } else {
            response.setAverageRating(null);
            response.setTotalRatings(0);
        }
        
        return response;
    }
    
    @Transactional(readOnly = true)
    public long getMovieCount() {
        return movieRepository.count();
    }
    
    @Transactional(readOnly = true)
    public List<MovieResponse> getMoviesByGenre(String genre) {
        return movieRepository.findByGenre(genre).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<MovieResponse> getMoviesByYear(Integer year) {
        return movieRepository.findByReleaseYear(year).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
}