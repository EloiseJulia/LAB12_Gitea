package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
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
        List<Movie> movies = movieRepository.findAll();
        return movies.stream()
                     .map(this::convertToResponse)
                     .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = findMovieById(id);
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        findMovieById(movieId);   // 仅校验存在
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            return null;
        }
        double sum = ratings.stream()
                            .mapToInt(Rating::getStars)
                            .sum();
        return Math.round((sum / ratings.size()) * 10.0) / 10.0; // 保留 1 位小数
    }

    private Movie findMovieById(Long id) {
        return movieRepository.findById(id)
                              .orElseThrow(() -> new MovieNotFoundException(id));
    }

    private MovieResponse convertToResponse(Movie movie) {
        Double averageRating = calculateAverageRating(movie);
        Integer totalRatings = movie.getRatings().size();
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

    private Double calculateAverageRating(Movie movie) {
        List<Rating> ratings = movie.getRatings();
        if (ratings.isEmpty()) {
            return null;
        }
        double sum = ratings.stream()
                            .mapToInt(Rating::getStars)
                            .sum();
        return Math.round((sum / ratings.size()) * 10.0) / 10.0;
    }
}