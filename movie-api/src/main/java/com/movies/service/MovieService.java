package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    // Constructor Injection (the recommended Clean Code style, without using @Autowired).
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // 1
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // 2
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    // 3
    public Double getAverageRating(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        List<Rating> ratings = movie.getRatings();
        
        if (ratings == null || ratings.isEmpty()) {
            return null; // if no rating, return null
        }

        return ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);
    }

    private MovieResponse convertToResponse(Movie movie) {
        Double avgRating = null;
        int totalRatings = 0;

        if (movie.getRatings() != null && !movie.getRatings().isEmpty()) {
            totalRatings = movie.getRatings().size();
            avgRating = movie.getRatings().stream()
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
                avgRating,
                totalRatings
        );
    }
}