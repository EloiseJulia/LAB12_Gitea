package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    // Constructor Injection
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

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
        Movie movie = findMovieOrThrow(movieId);
        List<Rating> ratings = movie.getRatings();

        if (ratings.isEmpty()) {
            return null;
        }

        double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();

        return sum / (double) ratings.size();
    }

    public void deleteMovie(Long id) {
        Movie movie = findMovieOrThrow(id);
        movieRepository.delete(movie);
    }

    // Helper method to avoid duplication (DRY Principle)
    private @NonNull Movie findMovieOrThrow(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Movie ID cannot be null");
        }
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return Objects.requireNonNull(movie);
    }

    private MovieResponse convertToResponse(Movie movie) {
        Double average = null;
        List<Rating> ratings = movie.getRatings();

        if (!ratings.isEmpty()) {
            double sum = ratings.stream().mapToInt(Rating::getStars).sum();
            average = sum / (double) ratings.size();
        }

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                average,
                ratings.size());
    }
}