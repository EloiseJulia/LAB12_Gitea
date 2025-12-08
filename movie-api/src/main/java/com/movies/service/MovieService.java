package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MovieService {
    // Inject Repositories using constructor injection
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    /**
     * Helper method to convert Movie Entity to MovieResponse DTO and calculate ratings.
     */
    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse response = new MovieResponse();
        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDirector(movie.getDirector());
        response.setReleaseYear(movie.getReleaseYear());
        response.setGenre(movie.getGenre());

        // Calculate Average Rating and Total Ratings
        if (movie.getRatings() != null && !movie.getRatings().isEmpty()) {
            double sum = movie.getRatings().stream()
                    .mapToInt(rating -> rating.getStars())
                    .sum();
            double average = sum / movie.getRatings().size();
            response.setAverageRating(average);
            response.setTotalRatings(movie.getRatings().size());
        } else {
            response.setAverageRating(null);
            response.setTotalRatings(0);
        }

        return response;
    }

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToResponse) // Use helper method for conversion/calculation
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

        if (movie.getRatings().isEmpty()) {
            return null; // Return null if no ratings yet
        }

        // Calculate average using stream
        double sum = movie.getRatings().stream()
                .mapToInt(rating -> rating.getStars())
                .sum();

        return sum / movie.getRatings().size();
    }
}