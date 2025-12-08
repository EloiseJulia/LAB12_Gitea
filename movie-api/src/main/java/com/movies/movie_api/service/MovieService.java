package com.movies.movie_api.service;

import com.movies.movie_api.dto.response.*;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final RatingService ratingService;

    public MovieService(MovieRepository movieRepository, RatingService ratingService) {
        this.movieRepository = movieRepository;
        this.ratingService = ratingService;
    }

    public Movie create(Movie movie) {
        return movieRepository.save(movie);
    }

    public MovieResponse getMovieWithRatings(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));

        List<RatingResponse> ratingResponses = movie.getRatings().stream()
                .map(ratingService::toResponse)
                .toList();

        double avg = movie.getRatings().stream()
                .mapToInt(r -> r.getStars())
                .average()
                .orElse(0);

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                avg,
                ratingResponses
        );
    }

    public List<Movie> findAll() {
        return movieRepository.findAll();
    }
}
