package com.movies.service;

import com.movies.entity.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MovieService {
    
    private final MovieRepository movieRepository;
    
    @Autowired
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }
    
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }
    
    public Optional<Movie> getMovieById(Long id) {
        return movieRepository.findById(id);
    }
    
    public Movie createMovie(Movie movie) {
        // Validate required fields
        if (movie.getTitle() == null || movie.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Movie title cannot be empty");
        }
        if (movie.getDirector() == null || movie.getDirector().trim().isEmpty()) {
            throw new IllegalArgumentException("Movie director cannot be empty");
        }
        if (movie.getReleaseDate() == null) {
            throw new IllegalArgumentException("Movie release date cannot be null");
        }
        return movieRepository.save(movie);
    }
    
    public Movie updateMovie(Long id, Movie movieDetails) {
        // Find movie or throw exception
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found with id: " + id));
        
        // Update only non-null fields (partial update)
        if (movieDetails.getTitle() != null && !movieDetails.getTitle().trim().isEmpty()) {
            movie.setTitle(movieDetails.getTitle());
        }
        if (movieDetails.getDirector() != null && !movieDetails.getDirector().trim().isEmpty()) {
            movie.setDirector(movieDetails.getDirector());
        }
        if (movieDetails.getReleaseDate() != null) {
            movie.setReleaseDate(movieDetails.getReleaseDate());
        }
        if (movieDetails.getDescription() != null) {
            movie.setDescription(movieDetails.getDescription());
        }
        
        return movieRepository.save(movie);
    }
    
    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new IllegalArgumentException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }
    
    public List<Movie> searchMoviesByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }
    
    public List<Movie> searchMoviesByDirector(String director) {
        return movieRepository.findByDirectorContainingIgnoreCase(director);
    }
}

