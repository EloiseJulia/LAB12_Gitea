package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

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
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        List<Integer> stars = ratingRepository.findByMovieId(movieId).stream()
                .map(rating -> rating.getStars())
                .collect(Collectors.toList());

        if (stars.isEmpty()) {
            return null;
        }
        return stars.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }

    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse response = new MovieResponse();
        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDirector(movie.getDirector());
        response.setReleaseYear(movie.getReleaseYear());
        response.setGenre(movie.getGenre());

        List<Integer> stars = movie.getRatings().stream()
                .map(rating -> rating.getStars())
                .collect(Collectors.toList());

        if (!stars.isEmpty()) {
            response.setAverageRating(stars.stream().mapToInt(Integer::intValue).average().orElse(0.0));
            response.setTotalRatings(stars.size());
        } else {
            response.setAverageRating(null);
            response.setTotalRatings(0);
        }
        return response;
    }
}
