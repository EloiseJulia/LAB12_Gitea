package com.movies.movie_api.service.impl;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.service.MovieService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;

    public MovieServiceImpl(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public List<Movie> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        for (Movie movie : movies) {
            movie.calculateAverageRating();
        }
        return movies;
    }

    @Override
    public Movie getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movie not found with id: " + id));
        movie.calculateAverageRating();
        return movie;
    }

    @Override
    @Transactional
    public Movie createMovie(Movie movie) {
        if (movieRepository.existsByTitle(movie.getTitle())) {
            throw new DataIntegrityViolationException("Movie with title '" + movie.getTitle() + "' already exists");
        }
        return movieRepository.save(movie);
    }

    @Override
    @Transactional
    public Movie updateMovie(Long id, Movie movie) {
        Movie existingMovie = getMovieById(id);

        if (!existingMovie.getTitle().equals(movie.getTitle()) && movieRepository.existsByTitle(movie.getTitle())) {
            throw new DataIntegrityViolationException("Movie with title '" + movie.getTitle() + "' already exists");
        }

        existingMovie.setTitle(movie.getTitle());
        existingMovie.setReleaseYear(movie.getReleaseYear());
        return movieRepository.save(existingMovie);
    }

    @Override
    @Transactional
    public void deleteMovie(Long id) {
        if (!existsById(id)) {
            throw new EntityNotFoundException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return movieRepository.existsById(id);
    }
}