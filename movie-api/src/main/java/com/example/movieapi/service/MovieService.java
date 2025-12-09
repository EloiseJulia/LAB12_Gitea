package com.example.movieapi.service;

import com.example.movieapi.entity.Movie;
import com.example.movieapi.repository.MovieRepository;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@CacheConfig(cacheNames = "movies")
public class MovieService {

    private final MovieRepository repository;

    public MovieService(MovieRepository repository) {
        this.repository = repository;
    }

    @Cacheable
    public java.util.List<Movie> findAll() {
        return repository.findAll();
    }

    @Cacheable(key = "#id")
    public Movie findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found: " + id));
    }

    @Caching(evict = {@CacheEvict(allEntries = true)})
    public Movie save(Movie movie) {
        return repository.save(movie);
    }

    @Caching(evict = {@CacheEvict(allEntries = true)})
    public Movie rate(Long id, double ratingValue) {
        Movie movie = findById(id);
        double newRating = (movie.getRating() * movie.getVoteCount() + ratingValue)
                / (movie.getVoteCount() + 1);
        movie.setRating(Math.round(newRating * 10) / 10.0);
        movie.setVoteCount(movie.getVoteCount() + 1);
        return repository.save(movie);
    }

    @Caching(evict = {@CacheEvict(allEntries = true)})
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}