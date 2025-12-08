package com.movies.demo.service;

import com.movies.demo.dto.MovieDetailsResponse;
import com.movies.demo.dto.MovieResponse;
import com.movies.demo.dto.RatingResponse;
import com.movies.demo.exception.MovieNotFoundException;
import com.movies.demo.model.Movie;
import com.movies.demo.model.Rating;
import com.movies.demo.repository.MovieRepository;
import com.movies.demo.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;
    private static final Logger log = LoggerFactory.getLogger(MovieService.class);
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
        log.debug("Fetching movie by ID: {}", id);
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Movie not found with ID: {}", id);
                    return new MovieNotFoundException(id);
                });
        log.debug("Movie found: {}", movie.getTitle());
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            log.warn("Attempted to get average rating for non-existent movie ID: {}", movieId);
            throw new MovieNotFoundException(movieId);
        }
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            log.debug("No ratings found for movie ID: {}", movieId);
            return null;
        }
        double sum = ratings.stream().mapToInt(Rating::getStars).sum();
        double average = sum / ratings.size();
        log.debug("Calculated average rating {} for movie ID: {}", average, movieId);
        return average;
    }

    public List<MovieResponse> getMoviesByGenre(String genre) {
        log.debug("Fetching movies by genre: {}", genre);
        return movieRepository.findByGenre(genre).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<MovieResponse> getMoviesByYear(Integer year) {
        log.debug("Fetching movies by release year: {}", year);
        return movieRepository.findByReleaseYear(year).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<MovieResponse> getMoviesByGenreAndYear(String genre, Integer year) {
        log.debug("Fetching movies by genre: {} and year: {}", genre, year);
        List<Movie> movies = movieRepository.findByGenre(genre).stream()
                .filter(movie -> movie.getReleaseYear().equals(year))
                .collect(Collectors.toList());
        return movies.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public MovieDetailsResponse getMovieDetails(Long id) {
        log.debug("Fetching movie details with ratings for ID: {}", id);
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));

        List<Rating> ratings = ratingRepository.findByMovieId(id);
        List<RatingResponse> ratingResponses = ratings.stream()
                .map(this::convertRatingToResponse)
                .collect(Collectors.toList());

        MovieDetailsResponse response = new MovieDetailsResponse();
        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDirector(movie.getDirector());
        response.setReleaseYear(movie.getReleaseYear());
        response.setGenre(movie.getGenre());
        response.setTotalRatings(ratingResponses.size());

        if (!ratingResponses.isEmpty()) {
            double avg = ratingResponses.stream()
                    .mapToInt(RatingResponse::getStars)
                    .average()
                    .orElse(0.0);
            response.setAverageRating(avg);
        } else {
            response.setAverageRating(null);
        }

        response.setRatings(ratingResponses);
        return response;
    }

    // 复用或新建转换方法（避免 RatingService 耦合）
    private RatingResponse convertRatingToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setUserName(rating.getUserName());
        response.setStars(rating.getStars());
        response.setComment(rating.getComment());
        response.setCreatedAt(rating.getCreatedAt());
        return response;
    }

    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse response = new MovieResponse();
        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDirector(movie.getDirector());
        response.setReleaseYear(movie.getReleaseYear());
        response.setGenre(movie.getGenre());

        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        response.setTotalRatings(ratings.size());
        if (!ratings.isEmpty()) {
            double avg = ratings.stream()
                    .mapToInt(Rating::getStars)
                    .average()
                    .orElse(0.0);
            response.setAverageRating(avg);
        } else {
            response.setAverageRating(null);
        }
        return response;
    }
}