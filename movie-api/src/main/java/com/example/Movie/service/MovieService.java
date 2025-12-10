package com.example.Movie.service;

import com.example.Movie.dto.MovieResponse;
import com.example.Movie.exception.MovieNotFoundException;
import com.example.Movie.model.Movie;
import com.example.Movie.model.Rating;
import com.example.Movie.repository.MovieRepository;
import com.example.Movie.repository.RatingRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Profile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional

public class MovieService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public MovieService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    @Cacheable(value = "movies", key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<MovieResponse> getAllMovies(Pageable pageable) {
        return movieRepository.findByDeletedFalse(pageable)
                .map(this::convertToResponse);
    }

    @Cacheable(value = "movie", key = "#id")
    public MovieResponse getMovieById(Long id) {
        Movie movie = findMovieById(id);
        return convertToResponse(movie);
    }

    @Cacheable(value = "averageRating", key = "#movieId")
    public Double getAverageRating(Long movieId) {
        if (!movieRepository.existsByIdAndDeletedFalse(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        /* 关键修复：只统计未删除的评分 */
        Double average = ratingRepository.calculateAverageRating(movieId);
        return average != null ? Math.round(average * 100.0) / 100.0 : 0.0;
    }

    public List<MovieResponse> searchMovies(String query, int limit) {
        return movieRepository.findByTitleContainingIgnoreCase(query)
                .stream()
                .limit(limit)
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<MovieResponse> getMoviesByGenre(String genre) {
        return movieRepository.findByGenre(genre)
                .stream()
                .filter(movie -> !movie.getDeleted())
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<MovieResponse> getTrendingMovies(String period, int limit) {
        LocalDateTime since = switch (period.toLowerCase()) {
            case "day"  -> LocalDateTime.now().minusDays(1);
            case "week" -> LocalDateTime.now().minusWeeks(1);
            case "month"-> LocalDateTime.now().minusMonths(1);
            default     -> LocalDateTime.now().minusWeeks(1);
        };
        Pageable pageable = Pageable.ofSize(limit);
        return movieRepository.findTrendingMovies(since, pageable)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Caching(evict = {
        @CacheEvict(value = "movies", allEntries = true),
        @CacheEvict(value = "movie", key = "#movie.id")
    })
    public MovieResponse createMovie(Movie movie) {
        Movie saved = movieRepository.save(movie);
        return convertToResponse(saved);
    }

    @Caching(evict = {
        @CacheEvict(value = "movies", allEntries = true),
        @CacheEvict(value = "movie", key = "#id")
    })
    public MovieResponse updateMovie(Long id, Movie movieDetails) {
        Movie movie = findMovieById(id);
        movie.setTitle(movieDetails.getTitle());
        movie.setDirector(movieDetails.getDirector());
        movie.setReleaseYear(movieDetails.getReleaseYear());
        movie.setGenre(movieDetails.getGenre());
        Movie updated = movieRepository.save(movie);
        return convertToResponse(updated);
    }

    @Caching(evict = {
        @CacheEvict(value = "movies", allEntries = true),
        @CacheEvict(value = "movie", key = "#id"),
        @CacheEvict(value = "averageRating", key = "#id")
    })
    public void deleteMovie(Long id) {
        Movie movie = findMovieById(id);
        movie.setDeleted(true);
        movie.setDeletedAt(LocalDateTime.now());
        movieRepository.save(movie);
    }

    public Long countMovies() {
        return movieRepository.count();
    }

    public List<Object[]> getMovieStatisticsByGenre() {
        return movieRepository.countMoviesByGenre();
    }

    /* ---------- private ---------- */
    private Movie findMovieById(Long id) {
        return movieRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    private MovieResponse convertToResponse(Movie movie) {
        Double averageRating = calculateAverageRating(movie);
        Integer totalRatings = (int) movie.getRatings()
                                          .stream()
                                          .filter(r -> !r.getDeleted())
                                          .count();
        Integer recentRatings = countRecentRatings(movie);

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getReleaseYear(),
                movie.getGenre(),
                averageRating,
                totalRatings,
                recentRatings,
                movie.getCreatedAt(),
                movie.getUpdatedAt());
    }

    private Double calculateAverageRating(Movie movie) {
        List<Rating> validRatings = movie.getRatings()
                                         .stream()
                                         .filter(r -> !r.getDeleted())
                                         .collect(Collectors.toList());
        if (validRatings.isEmpty()) return 0.0;

        double sum = validRatings.stream()
                                 .mapToInt(Rating::getStars)
                                 .sum();
        return Math.round((sum / validRatings.size()) * 100.0) / 100.0;
    }

    private Integer countRecentRatings(Movie movie) {
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        return (int) movie.getRatings()
                          .stream()
                          .filter(r -> !r.getDeleted())
                          .filter(r -> r.getCreatedAt().isAfter(oneWeekAgo))
                          .count();
    }
}