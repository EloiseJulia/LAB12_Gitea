package com.movies.service;

import com.movies.dto.MovieDetailsResponse;
import com.movies.dto.MovieResponse;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private static final Logger log = LoggerFactory.getLogger(MovieService.class);

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public List<MovieResponse> getAllMovies() {
        log.debug("Fetching all movies");
        return movieRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<MovieResponse> getMoviesByGenre(String genre) {
        log.debug("Fetching movies by genre: {}", genre);
        return movieRepository.findByGenre(genre).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<MovieResponse> getMoviesByYear(Integer year) {
        log.debug("Fetching movies by year: {}", year);
        return movieRepository.findByReleaseYear(year).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Movie not found with id: {}", id);
                    return new MovieNotFoundException(id);
                });
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            log.warn("Cannot compute average: Movie {} not found", movieId);
            throw new MovieNotFoundException(movieId);
        }
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            log.debug("No ratings yet for movie {}", movieId);
            return null;
        }
        double avg = ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);
        log.debug("Average rating for movie {} is {}", movieId, avg);
        return avg;
    }

    public MovieDetailsResponse getMovieDetails(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Movie details requested but not found: {}", id);
                    return new MovieNotFoundException(id);
                });
        List<Rating> ratings = ratingRepository.findByMovieId(id);
        MovieResponse movieResp = convertToResponse(movie);
        List<RatingResponse> ratingResps = ratings.stream()
                .map(this::convertToRatingResponse)
                .collect(Collectors.toList());
        return new MovieDetailsResponse(movieResp, ratingResps);
    }

    private MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = movie.getRatings();
        Integer total = ratings.size();
        Double avg = total > 0 ? ratings.stream().mapToInt(Rating::getStars).average().orElse(0.0) : null;
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                avg,
                total);
    }

    private RatingResponse convertToRatingResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getUserName(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt());
    }
}