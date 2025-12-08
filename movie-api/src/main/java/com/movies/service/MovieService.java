package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        validateMovieExists(movieId);
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        return calculateAverage(ratings);
    }

    public MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        Double averageRating = calculateAverage(ratings);
        int totalRatings = ratings.size();
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                totalRatings
        );
    }

    private void validateMovieExists(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
    }

    private Double calculateAverage(List<Rating> ratings) {
        if (ratings.isEmpty()) {
            return null;
        }
        double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();
        return sum / ratings.size();
    }
}
