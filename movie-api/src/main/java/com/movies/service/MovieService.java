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
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        
        if (ratings.isEmpty()) {
            return null;
        }
        
        double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();
        
        return sum / ratings.size();
    }

    private MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        
        Double averageRating = null;
        if (!ratings.isEmpty()) {
            double sum = ratings.stream()
                    .mapToInt(Rating::getStars)
                    .sum();
            averageRating = sum / ratings.size();
        }
        
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                ratings.size()
        );
    }
}




