package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MovieService {
    @Autowired
    private MovieRepository repository;

    public List<Movie> getAllMovies() {
        return repository.findAll();
    }

    public Movie createMovie(Movie movie) {
        if (movie.getRating() < 0 || movie.getRating() > 10) {
            throw new IllegalArgumentException("Rating must be between 0 and 10");
        }
        return repository.save(movie);
    }
}
