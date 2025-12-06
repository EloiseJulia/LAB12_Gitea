package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

// Provides read-only operations around movies and their aggregated ratings.
@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    // Returns a lightweight view of every movie for list endpoints.
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = findMovieOrThrow(id);
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        findMovieOrThrow(movieId);
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            return null;
        }
        return ratings.stream()
            .mapToInt(Rating::getStars)
            .average()
            .orElse(0.0);
    }

    // Maps the entity to the DTO while calculating summary numbers once.
    public MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = movie.getRatings();
        Double averageRating = ratings.isEmpty()
            ? null
            : ratings.stream().mapToInt(Rating::getStars).average().orElse(0.0);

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

    // Ensures downstream methods never deal with null movie references.
    private Movie findMovieOrThrow(Long id) {
        return movieRepository.findById(id)
            .orElseThrow(() -> new MovieNotFoundException(id));
    }
}

