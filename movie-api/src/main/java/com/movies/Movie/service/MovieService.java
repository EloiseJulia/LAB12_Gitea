package com.movies.Movie.service;

import com.movies.Movie.dto.MovieResponse;
import com.movies.Movie.dto.RatingResponse;
import com.movies.Movie.exception.MovieNotFoundException;
import com.movies.Movie.model.Movie;
import com.movies.Movie.model.Rating;
import com.movies.Movie.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    @Transactional
    public MovieResponse createMovie(Movie movie) {
        Movie savedMovie = movieRepository.save(movie);
        return mapToMovieResponse(savedMovie);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::mapToMovieResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return mapToMovieResponse(movie);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getMoviesByGenre(String genre) {
        return movieRepository.findByGenre(genre).stream()
                .map(this::mapToMovieResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MovieResponse updateMovie(Long id, Movie updatedMovie) {
        Movie existingMovie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        
        existingMovie.setTitle(updatedMovie.getTitle());
        existingMovie.setGenre(updatedMovie.getGenre());
        existingMovie.setReleaseYear(updatedMovie.getReleaseYear());
        
        Movie savedMovie = movieRepository.save(existingMovie);
        return mapToMovieResponse(savedMovie);
    }

    @Transactional
    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new MovieNotFoundException(id);
        }
        movieRepository.deleteById(id);
    }

    private MovieResponse mapToMovieResponse(Movie movie) {
        List<RatingResponse> ratingResponses = movie.getRatings().stream()
                .map(rating -> new RatingResponse(
                        rating.getId(),
                        rating.getUsername(),
                        rating.getScore(),
                        rating.getComment()
                ))
                .collect(Collectors.toList());

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getReleaseYear(),
                movie.getAverageRating(),
                ratingResponses
        );
    }
}