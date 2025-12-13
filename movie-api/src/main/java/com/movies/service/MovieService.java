package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    // 构造函数注入
    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long id) {
        // 验证ID是否有效
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Movie ID must be a positive number");
        }
        
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        return convertToResponse(movie);
    }

    public Double getAverageRating(Long movieId) {
        // 验证ID是否有效
        if (movieId == null || movieId <= 0) {
            throw new IllegalArgumentException("Movie ID must be a positive number");
        }
        
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            return null;
        }
        
        double sum = ratings.stream()
                .mapToInt(Rating::getStars)
                .sum();
        return sum / ratings.size();
    }

    // 转换实体到DTO
    private MovieResponse convertToResponse(Movie movie) {
        List<Rating> ratings = ratingRepository.findByMovieId(movie.getId());
        Double average = ratings.isEmpty() ? null : 
                ratings.stream().mapToInt(Rating::getStars).average().getAsDouble();
        
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                average,
                ratings.size()
        );
    }
}