package com.movies.moviesapi.service;

import com.movies.moviesapi.dto.MovieResponse;
import com.movies.moviesapi.exception.MovieNotFoundException; // 确保这里不报错
import com.movies.moviesapi.model.Movie;
import com.movies.moviesapi.model.Rating;
import com.movies.moviesapi.repository.MovieRepository;
import com.movies.moviesapi.repository.RatingRepository;
import org.springframework.stereotype.Service;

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
        return movieRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            return null;
        }
        return ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);
    }

    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse response = new MovieResponse();
        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDirector(movie.getDirector());
        response.setReleaseYear(movie.getReleaseYear());
        response.setGenre(movie.getGenre());
        // Simple logic for response, avoiding null pointer
        List<Rating> ratings = movie.getRatings();
        if (ratings != null && !ratings.isEmpty()) {
            response.setTotalRatings(ratings.size());
            double avg = ratings.stream().mapToInt(Rating::getStars).average().orElse(0.0);
            response.setAverageRating(avg);
        } else {
            response.setTotalRatings(0);
            response.setAverageRating(null);
        }
        return response;
    }
}