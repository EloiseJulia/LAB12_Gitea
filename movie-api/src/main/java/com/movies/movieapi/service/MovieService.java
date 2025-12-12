package com.movies.movieapi.service;

import com.movies.movieapi.dto.MovieResponse;
import com.movies.movieapi.exception.InvalidRatingException;
import com.movies.movieapi.exception.MovieNotFoundException;
import com.movies.movieapi.model.Movie;
import com.movies.movieapi.model.Rating;
import com.movies.movieapi.repository.MovieRepository;
import com.movies.movieapi.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    // Constructor injection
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
        if (id == null) {
            throw new InvalidRatingException("Movie ID cannot be null");
        }

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        if (movieId == null) {
            throw new InvalidRatingException("Movie ID cannot be null");
        }
        movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            return null;
        }

        return ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);
    }

    // Delete a movie by id
    @SuppressWarnings("null")
    public void deleteMovie(Long id) {
        if (id == null) {
            throw new InvalidRatingException("Movie ID cannot be null");
        }
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));

        movieRepository.delete(movie);
    }

    private MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        Double averageRating = null;

        if (!ratings.isEmpty()) {
            averageRating = ratings.stream()
                    .mapToInt(Rating::getStars)
                    .average()
                    .orElse(0.0);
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
