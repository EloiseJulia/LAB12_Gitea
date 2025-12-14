package com.movies.service;

import com.movies.dto.MovieDTO;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<MovieDTO> getAllMovieDTOs() {
        return movieRepository.findAll().stream()
                .map(m -> new MovieDTO(m.getId(), m.getTitle(), m.getReleaseYear()))
                .collect(Collectors.toList());
    }

    public MovieDTO getMovieDTOById(Long id) {
        Optional<Movie> movie = movieRepository.findById(id);
        if (movie.isPresent()) {
            Movie m = movie.get();
            return new MovieDTO(m.getId(), m.getTitle(), m.getReleaseYear());
        }
        throw new MovieNotFoundException("Movie not found with id: " + id);
    }

    public MovieDTO createMovie(MovieDTO dto) {
        Movie movie = new Movie(null, dto.getTitle(), dto.getReleaseYear());
        Movie saved = movieRepository.save(movie);
        return new MovieDTO(saved.getId(), saved.getTitle(), saved.getReleaseYear());
    }

    public MovieDTO updateMovie(Long id, MovieDTO dto) {
        Optional<Movie> optionalMovie = movieRepository.findById(id);
        if (optionalMovie.isPresent()) {
            Movie movie = optionalMovie.get();
            movie.setTitle(dto.getTitle());
            movie.setReleaseYear(dto.getReleaseYear());
            Movie updated = movieRepository.save(movie);
            return new MovieDTO(updated.getId(), updated.getTitle(), updated.getReleaseYear());
        }
        throw new MovieNotFoundException("Movie not found with id: " + id);
    }

    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new MovieNotFoundException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }
}