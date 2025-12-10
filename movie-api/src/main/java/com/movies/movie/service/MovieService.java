package com.movies.movie.service;

import com.movies.movie.dto.MovieResponse;
import com.movies.movie.exception.MovieNotFoundException;
import com.movies.movie.model.Movie;
import com.movies.movie.model.Rating;
import com.movies.movie.repository.MovieRepository;
import com.movies.movie.repository.RatingRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import java.util.OptionalDouble;

@Service
public class MovieService {

    private MovieRepository movieRepository;
    private RatingRepository ratingRepository;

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
        Movie movie = findMovieByIdOrThrow(id);
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {

        List<Rating> ratings = ratingRepository.findByMovieId(movieId);

        if (ratings.isEmpty()) {
            return null;
        }

        OptionalDouble average = ratings.stream()
                .mapToDouble(Rating::getStars)
                .average();

        return average.isPresent() ? average.getAsDouble() : null;
    }

    private Movie findMovieByIdOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

        public MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = movie.getRatings() != null ? movie.getRatings() : List.of();
        Double averageRating = null;

        if (!ratings.isEmpty()) {
            OptionalDouble average = ratings.stream()
                    .mapToDouble(Rating::getStars)
                    .average();
            averageRating = average.isPresent() ? average.getAsDouble() : null;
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