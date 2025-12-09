package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MovieService {
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }
    
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public List<MovieResponse> searchMovies(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList(); 
        }
        
        return movieRepository.findByTitleContainingIgnoreCaseOrDirectorContainingIgnoreCaseOrGenreContainingIgnoreCase(
                        keyword, keyword, keyword).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public Double getAverageRating(Long movieId) {
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings == null || ratings.isEmpty()) {
            return null;
        }
        
        double sum = ratings.stream()
                .mapToDouble(r -> r.getStars() != null ? r.getStars() : 0)
                .sum();
        return sum / ratings.size();
    }

    public Movie saveMovie(Movie movie) {
    return movieRepository.save(movie); 
    }
    
    private MovieResponse convertToResponse(Movie movie) {
        Double averageRating = getAverageRating(movie.getId());
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        int totalRatings = (ratings != null) ? ratings.size() : 0;
        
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
}