package com.movies.service;
import com.movies.dto.MovieResponse;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class MovieService {
    private final MovieRepository movieRepository;
    public MovieService(MovieRepository movieRepository) { this.movieRepository = movieRepository; }
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new RuntimeException("Movie not found"));
        return mapToResponse(movie);
    }
    private MovieResponse mapToResponse(Movie movie) {
        MovieResponse res = new MovieResponse();
        res.setId(movie.getId()); res.setTitle(movie.getTitle());
        res.setDirector(movie.getDirector()); res.setReleaseYear(movie.getReleaseYear()); res.setGenre(movie.getGenre());
        if (movie.getRatings().isEmpty()) { res.setAverageRating(0.0); }
        else { res.setAverageRating(movie.getRatings().stream().mapToInt(Rating::getStars).average().orElse(0.0)); }
        return res;
    }
}
