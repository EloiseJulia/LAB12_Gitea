package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll()
                .stream()
                .map(this::mapToMovieResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return mapToMovieResponse(movie);
    }

    public Movie saveMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    private MovieResponse mapToMovieResponse(Movie movie) {
        double averageRating = 0.0;
        int totalRatings = 0;

        if (movie.getRatings() != null && !movie.getRatings().isEmpty()) {
            totalRatings = movie.getRatings().size();

            double sum = movie.getRatings().stream()
                    .mapToDouble(rating -> rating.getStars())
                    .sum();

            averageRating = Math.round((sum / totalRatings) * 10.0) / 10.0;
        }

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
}