package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {
    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public RatingService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        Rating rating = new Rating(movie, request.getUserName(), request.getStars(), request.getComment());
        Rating saved = ratingRepository.save(rating);

        return new RatingResponse(
                saved.getId(),
                saved.getUserName(),
                saved.getStars(),
                saved.getComment(),
                saved.getCreatedAt());
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        return ratingRepository.findByMovieId(movieId).stream()
                .map(r -> new RatingResponse(
                        r.getId(), r.getUserName(), r.getStars(), r.getComment(), r.getCreatedAt()))
                .collect(Collectors.toList());
    }
}