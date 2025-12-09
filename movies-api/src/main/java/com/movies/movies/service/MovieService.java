package com.movies.movies.service;

import com.movies.movies.dto.MovieResponse;
import com.movies.movies.exception.MovieNotFoundException;
import com.movies.movies.model.Movie;
import com.movies.movies.model.Rating;
import com.movies.movies.repository.MovieRepository;
import com.movies.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private static final int RATING_SCALE_MIN = 1;
    private static final int RATING_SCALE_MAX = 5;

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

        double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();

        return sum / ratings.size();
    }

    private Movie findMovieOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    private MovieResponse convertToResponse(Movie movie) {
        Double averageRating = getAverageRating(movie.getId());
        int totalRatings = movie.getRatings().size();

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                totalRatings);
    }
}
