package com.xianqinglin.movies.service;

import com.xianqinglin.movies.dto.MovieResponse;
import com.xianqinglin.movies.exception.MovieNotFoundException;
import com.xianqinglin.movies.model.Movie;
import com.xianqinglin.movies.model.Rating;
import com.xianqinglin.movies.repository.MovieRepository;
import com.xianqinglin.movies.repository.RatingRepository;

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
        return movieRepository.findAll()
                .stream()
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
                .orElse(-1);
    }

    MovieResponse convertToResponse(Movie movie) {
        Double avg = getAverageRating(movie.getId());
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                avg,
                ratings.stream()
                        .mapToInt(Rating::getStars)
                        .sum());
    }
}