package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MovieService {
    
    private static final Logger logger = LoggerFactory.getLogger(MovieService.class);
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    public List<MovieResponse> getAllMovies() {
        logger.info("Fetching all movies");
        return movieRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public MovieResponse getMovieById(Long id) {
        logger.info("Fetching movie with id: {}", id);
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }
    
    public Double getAverageRating(Long movieId) {
        logger.info("Calculating average rating for movie id: {}", movieId);
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        return ratingRepository.findAverageRatingByMovieId(movieId);
    }
    
    public List<MovieResponse> getMoviesByGenre(String genre) {
        logger.info("Fetching movies by genre: {}", genre);
        return movieRepository.findByGenre(genre).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<MovieResponse> searchMovies(String keyword) {
        logger.info("Searching movies with keyword: {}", keyword);
        return movieRepository.findByTitleContainingIgnoreCase(keyword).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    private MovieResponse convertToResponse(Movie movie) {
        return MovieResponse.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .director(movie.getDirector())
                .releaseYear(movie.getReleaseYear())
                .genre(movie.getGenre())
                .averageRating(movie.getAverageRating())
                .totalRatings(movie.getTotalRatings())
                .createdAt(movie.getCreatedAt())
                .updatedAt(movie.getUpdatedAt())
                .build();
    }
}