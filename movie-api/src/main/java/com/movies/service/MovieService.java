package com.movies.service;

import com.movies.dto.MovieDTO;
import com.movies.exception.DuplicateResourceException;
import com.movies.exception.ResourceNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MovieService {
    
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    
    public List<MovieDTO> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public MovieDTO getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", id));
        return convertToDTO(movie);
    }
    
    public MovieDTO createMovie(MovieDTO movieDTO) {
        if (movieRepository.existsByTitleIgnoreCase(movieDTO.getTitle())) {
            throw new DuplicateResourceException("Movie with title '" + movieDTO.getTitle() + "' already exists");
        }
        
        Movie movie = convertToEntity(movieDTO);
        Movie savedMovie = movieRepository.save(movie);
        return convertToDTO(savedMovie);
    }
    
    public MovieDTO updateMovie(Long id, MovieDTO movieDTO) {
        Movie existingMovie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", id));
        
        // Check if another movie with the same title exists
        movieRepository.findByTitleIgnoreCase(movieDTO.getTitle())
                .ifPresent(movie -> {
                    if (!movie.getId().equals(id)) {
                        throw new DuplicateResourceException("Movie with title '" + movieDTO.getTitle() + "' already exists");
                    }
                });
        
        existingMovie.setTitle(movieDTO.getTitle());
        existingMovie.setDirector(movieDTO.getDirector());
        existingMovie.setGenre(movieDTO.getGenre());
        existingMovie.setReleaseDate(movieDTO.getReleaseDate());
        existingMovie.setDescription(movieDTO.getDescription());
        
        Movie updatedMovie = movieRepository.save(existingMovie);
        return convertToDTO(updatedMovie);
    }
    
    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie", id);
        }
        movieRepository.deleteById(id);
    }
    
    public List<MovieDTO> searchMoviesByTitle(String title) {
        return movieRepository.searchByTitle(title).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<MovieDTO> getMoviesByDirector(String director) {
        return movieRepository.findByDirector(director).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<MovieDTO> getMoviesByGenre(String genre) {
        return movieRepository.findByGenre(genre).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private MovieDTO convertToDTO(Movie movie) {
        Double averageRating = ratingRepository.getAverageRatingByMovieId(movie.getId());
        Long ratingCount = ratingRepository.countByMovieId(movie.getId());
        
        return MovieDTO.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .director(movie.getDirector())
                .genre(movie.getGenre())
                .releaseDate(movie.getReleaseDate())
                .description(movie.getDescription())
                .averageRating(averageRating != null ? averageRating : 0.0)
                .ratingCount(ratingCount != null ? ratingCount.intValue() : 0)
                .build();
    }
    
    private Movie convertToEntity(MovieDTO dto) {
        return Movie.builder()
                .title(dto.getTitle())
                .director(dto.getDirector())
                .genre(dto.getGenre())
                .releaseDate(dto.getReleaseDate())
                .description(dto.getDescription())
                .build();
    }
}

