package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {
    private final MovieRepository movieRepository;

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

    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse response = new MovieResponse();
        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDirector(movie.getDirector());
        response.setReleaseYear(movie.getReleaseYear());
        response.setGenre(movie.getGenre());
        
        List<Rating> ratings = movie.getRatings();
        if (ratings != null && !ratings.isEmpty()) {
            double avg = ratings.stream().mapToInt(Rating::getStars).average().orElse(0.0);
            response.setAverageRating(Math.round(avg * 10.0) / 10.0);
            response.setTotalRatings(ratings.size());
        } else {
            response.setAverageRating(null);
            response.setTotalRatings(0);
        }
        return response;
    }
}
