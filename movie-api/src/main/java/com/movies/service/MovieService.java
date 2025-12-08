package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    private final MovieRepository repository;

    public MovieService(MovieRepository repository) {
        this.repository = repository;
    }

    public List<MovieResponse> getAllMovies() {
        return repository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieResponseById(Long id) {
        Movie movie = repository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Movie getMovieEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    public MovieResponse addMovie(Movie movie) {
        return convertToResponse(repository.save(movie));
    }

    public Double getAverageRating(Long movieId) {
        Movie movie = getMovieEntityById(movieId);
        List<Rating> ratings = movie.getRatings();
        if (ratings.isEmpty()) return null;
        
        double sum = ratings.stream().mapToInt(Rating::getStars).sum();
        return sum / ratings.size();
    }

    private MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = movie.getRatings();
        Double avg = null;
        if (ratings != null && !ratings.isEmpty()) {
            double sum = ratings.stream().mapToInt(Rating::getStars).sum();
            avg = sum / ratings.size();
        }
        return new MovieResponse(
            movie.getId(), movie.getTitle(), movie.getDirector(), 
            movie.getReleaseYear(), movie.getGenre(), avg, 
            ratings != null ? ratings.size() : 0
        );
    }
}