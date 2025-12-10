package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {
    private final MovieRepository repo;

    public MovieService(MovieRepository repo) {
        this.repo = repo;
    }

    public Movie getMovieById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found"));
    }

    public Movie saveMovie(Movie movie) {
        return repo.save(movie);
    }

    public List<Movie> findAll() {
        return repo.findAll();
    }
}