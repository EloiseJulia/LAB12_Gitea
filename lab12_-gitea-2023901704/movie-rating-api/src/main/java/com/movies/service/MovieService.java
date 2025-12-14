package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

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
        return movieRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }

        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        return calculateAverageRating(ratings);
    }

    private MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = movie.getRatings() != null ? movie.getRatings() : Collections.emptyList();
        int totalRatings = ratings.size();
        Double averageRating = calculateAverageRating(ratings);

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                totalRatings);
    }

    private Double calculateAverageRating(List<Rating> ratings) {
        if (ratings == null || ratings.isEmpty()) {
            return null;
        }

        double average = ratings.stream()
                .map(Rating::getStars)
                .filter(this::isValidStars)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(Double.NaN);

        return Double.isNaN(average) ? null : average;
    }

    private boolean isValidStars(Integer stars) {
        return stars != null && stars >= MIN_RATING && stars <= MAX_RATING;
    }
}
