package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MovieService {
    
    @Autowired
    private MovieRepository movieRepository;

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public Optional<Movie> getMovieById(Long id) {
        return movieRepository.findById(id);
    }

    public Movie createMovie(Movie movie) {
        validateMovie(movie);
        return movieRepository.save(movie);
    }

    public Movie updateMovie(Long id, Movie movieDetails) {
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Movie not found with id: " + id));
        
        validateMovie(movieDetails);
        
        movie.setTitle(movieDetails.getTitle());
        movie.setDirector(movieDetails.getDirector());
        movie.setReleaseYear(movieDetails.getReleaseYear());
        movie.setDescription(movieDetails.getDescription());
        
        return movieRepository.save(movie);
    }

    public void deleteMovie(Long id) {
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Movie not found with id: " + id));
        movieRepository.delete(movie);
    }

    public List<Movie> searchMoviesByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Movie> searchMoviesByDirector(String director) {
        return movieRepository.findByDirectorContainingIgnoreCase(director);
    }

    public List<Movie> searchMoviesByKeyword(String keyword) {
        return movieRepository.searchByKeyword(keyword);
    }

    public List<Movie> getMoviesByYearRange(Integer startYear, Integer endYear) {
        if (startYear > endYear) {
            throw new IllegalArgumentException("Start year must be less than or equal to end year");
        }
        return movieRepository.findByReleaseYearBetween(startYear, endYear);
    }

    private void validateMovie(Movie movie) {
        if (movie.getTitle() == null || movie.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Movie title is required");
        }
        if (movie.getDirector() == null || movie.getDirector().trim().isEmpty()) {
            throw new IllegalArgumentException("Movie director is required");
        }
        if (movie.getReleaseYear() == null) {
            throw new IllegalArgumentException("Movie release year is required");
        }
        if (movie.getReleaseYear() < 1888 || movie.getReleaseYear() > 2100) {
            throw new IllegalArgumentException("Release year must be between 1888 and 2100");
        }
    }
}
