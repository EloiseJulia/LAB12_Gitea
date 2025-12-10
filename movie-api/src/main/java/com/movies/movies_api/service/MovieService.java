package com.movies.movies_api.service;

import org.springframework.stereotype.Service;

import com.movies.movies_api.dto.MovieResponse;
import com.movies.movies_api.exception.MovieNotFoundException;
import com.movies.movies_api.model.Movie;
import com.movies.movies_api.model.Rating;
import com.movies.movies_api.repository.MovieRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public MovieResponse addMovie(Movie movie) {
        Movie savedMovie = movieRepository.save(movie);
        return convertToResponse(savedMovie);
    }

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));

        MovieResponse response = convertToResponse(movie);
        return response;
    }

    public Double getAverageRating(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        List<Rating> ratings = movie.getRatings();

        if (ratings == null || ratings.isEmpty()) {
            return null;
        }

        return ratings.stream()
                .mapToDouble(Rating::getStars)
                .average()
                .orElse(0.0);
    }

    public MovieResponse convertToResponse(Movie movie) {
        double averageRating = movie.getRatings().stream().mapToDouble(rating -> rating.getStars()).average()
                .orElse(0.0);

        int totalRatings = movie.getRatings().stream().mapToInt(rating -> rating.getStars()).sum();

        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getDirector(), movie.getReleaseYear(),
                movie.getGenre(), averageRating, totalRatings);
    }

    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new MovieNotFoundException(id);
        }
        movieRepository.deleteById(id);
    }
}
