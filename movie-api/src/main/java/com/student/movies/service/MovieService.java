package com.student.movies.service;

import com.student.movies.dto.MovieRequest;
import com.student.movies.dto.MovieResponse;
import com.student.movies.exception.ResourceNotFoundException;
import com.student.movies.model.Movie;
import com.student.movies.model.Rating;
import com.student.movies.repository.MovieRepository;
import com.student.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public List<MovieResponse> getAllMovies() {
        List<Movie> movies = movieRepository.findAll();
        return movies.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie with id " + id + " not found"));
        return convertToResponse(movie);
    }

    public MovieResponse createMovie(MovieRequest req) {
        Movie m = new Movie(
                req.getTitle(),
                req.getDescription(),
                req.getReleaseYear(),
                req.getDirector(),
                req.getGenre());
        Movie saved = movieRepository.save(m);
        return convertToResponse(saved);
    }

    public Double getAverageRating(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie with id " + movieId + " not found");
        }
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings == null || ratings.isEmpty())
            return null;
        double sum = ratings.stream().mapToInt(Rating::getStars).sum();
        return sum / (double) ratings.size();
    }

    private MovieResponse convertToResponse(Movie movie) {
        MovieResponse res = new MovieResponse();
        res.setId(movie.getId());
        res.setTitle(movie.getTitle());
        res.setDirector(movie.getDirector());
        res.setReleaseYear(movie.getReleaseYear());
        res.setGenre(movie.getGenre());

        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        if (ratings == null || ratings.isEmpty()) {
            res.setAverageRating(null);
            res.setTotalRatings(0);
        } else {
            double avg = ratings.stream().mapToInt(Rating::getStars).average().orElse(0.0);
            res.setAverageRating(avg);
            res.setTotalRatings(ratings.size());
        }

        return res;
    }

    public MovieResponse updateMovie(Long id, MovieRequest req) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie with id " + id + " not found"));

        movie.setTitle(req.getTitle());
        movie.setDescription(req.getDescription());
        movie.setReleaseYear(req.getReleaseYear());
        movie.setDirector(req.getDirector());
        movie.setGenre(req.getGenre());

        Movie saved = movieRepository.save(movie);
        return convertToResponse(saved);
    }

    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie with id " + id + " not found");
        }
        movieRepository.deleteById(id);
    }

}
