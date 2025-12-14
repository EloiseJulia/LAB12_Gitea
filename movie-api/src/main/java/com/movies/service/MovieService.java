package com.movies.service;

import org.springframework.stereotype.Service;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;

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
        return movieRepository.findAll().stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        movieRepository.findById(movieId).orElseThrow(() -> new MovieNotFoundException(movieId));
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) return null;
        double sum = ratings.stream().mapToInt(Rating::getStars).sum();
        return sum / ratings.size();
    }

    public MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        Double avg = ratings.isEmpty() ? null : ratings.stream().mapToInt(Rating::getStars).average().orElse(Double.NaN);
        Integer total = ratings.size();
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getDirector(), movie.getReleaseYear(), movie.getGenre(), avg, total);
    }
}
