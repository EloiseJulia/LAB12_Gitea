package com.movies.service;

import org.springframework.stereotype.Service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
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

    /**
     * Get movie by ID
     */
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));

        return convertToResponse(movie);
    }

    /**
     * Calculate average rating for a movie
     */
    public Double getAverageRating(Long movieId) {
        // Check if movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }

        // Retrieve ratings using repository
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);

        return calculateAverageRating(ratings);
    }

    /**
     * Convert Movie entity to response DTO
     */
    private MovieResponse convertToResponse(Movie movie) {
        // Retrieve ratings for the movie
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        Double averageRating = calculateAverageRating(ratings);
        Integer totalRatings = ratings.size();

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                totalRatings);
    }

    /**
     * Calculate average rating
     */
    private Double calculateAverageRating(List<Rating> ratings) {
        if (ratings == null || ratings.isEmpty()) {
            return 0.0;
        }

        double average = ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);

        // Round to 1 decimal place
        return Math.round(average * 10.0) / 10.0;
    }
}