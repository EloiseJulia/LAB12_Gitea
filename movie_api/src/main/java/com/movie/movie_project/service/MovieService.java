package com.movie.movie_project.service;

import com.movie.movie_project.dto.MovieResponse;
import com.movie.movie_project.exception.MovieNotFoundException;
import com.movie.movie_project.model.Movie;
import com.movie.movie_project.model.Rating;
import com.movie.movie_project.repository.MovieRepository;
import com.movie.movie_project.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    // private static final int MIN_RATING = 1;
    // private static final int MAX_RATING = 5;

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
        Objects.requireNonNull(id, "id must not be null");
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        Objects.requireNonNull(movieId, "movieId must not be null");
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty())
            return null;
        double sum = ratings.stream().mapToInt(Rating::getStars).sum();
        return sum / ratings.size();
    }

    MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = movie.getRatings();
        Double average = null;
        int total = 0;
        if (ratings != null && !ratings.isEmpty()) {
            total = ratings.size();
            double sum = ratings.stream().mapToInt(Rating::getStars).sum();
            average = sum / (double) total;
        }
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                average,
                total);
    }
}
