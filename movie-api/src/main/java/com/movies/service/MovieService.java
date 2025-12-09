package com.movies.service;

import com.movies.dto.MovieDTO;
import com.movies.entity.Movie;
import com.movies.exception.MovieNotFoundException;
import com.movies.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MovieService {
    
    private final MovieRepository movieRepository;
    
    @Transactional(readOnly = true)
    public List<MovieDTO> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public MovieDTO getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id));
        return convertToDTO(movie);
    }
    
    public MovieDTO createMovie(MovieDTO movieDTO) {
        Movie movie = Movie.builder()
                .title(movieDTO.getTitle())
                .director(movieDTO.getDirector())
                .releaseYear(movieDTO.getReleaseYear())
                .description(movieDTO.getDescription())
                .build();
        
        Movie savedMovie = movieRepository.save(movie);
        log.info("Created movie: {}", savedMovie.getTitle());
        return convertToDTO(savedMovie);
    }
    
    public MovieDTO updateMovie(Long id, MovieDTO movieDTO) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id));
        
        movie.setTitle(movieDTO.getTitle());
        movie.setDirector(movieDTO.getDirector());
        movie.setReleaseYear(movieDTO.getReleaseYear());
        movie.setDescription(movieDTO.getDescription());
        
        Movie updatedMovie = movieRepository.save(movie);
        log.info("Updated movie: {}", updatedMovie.getTitle());
        return convertToDTO(updatedMovie);
    }
    
    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new MovieNotFoundException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
        log.info("Deleted movie with id: {}", id);
    }
    
    private MovieDTO convertToDTO(Movie movie) {
        return MovieDTO.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .director(movie.getDirector())
                .releaseYear(movie.getReleaseYear())
                .description(movie.getDescription())
                .averageRating(movie.getAverageRating())
                .build();
    }
}