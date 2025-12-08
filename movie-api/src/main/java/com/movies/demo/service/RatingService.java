package com.movies.demo.service;

import com.movies.demo.dto.AddRatingRequest;
import com.movies.demo.dto.RatingResponse;
import com.movies.demo.exception.MovieNotFoundException;
import com.movies.demo.model.Movie;
import com.movies.demo.model.Rating;
import com.movies.demo.repository.MovieRepository;
import com.movies.demo.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;
    private static final Logger log = LoggerFactory.getLogger(RatingService.class);

    public RatingService(MovieRepository movieRepository, RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        log.debug("Adding rating for movie ID: {} by user: {}", request.getMovieId(), request.getUserName());

        if (!movieRepository.existsById(request.getMovieId())) {
            log.warn("Cannot add rating: movie ID {} not found", request.getMovieId());
            throw new MovieNotFoundException(request.getMovieId());
        }

        Movie movie = movieRepository.findById(request.getMovieId()).get();
        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(request.getUserName());
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());

        Rating saved = ratingRepository.save(rating);
        log.info("New rating added: ID {}, stars {}, movie '{}'",
                saved.getId(), saved.getStars(), movie.getTitle());
        return convertToResponse(saved);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private RatingResponse convertToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setUserName(rating.getUserName());
        response.setStars(rating.getStars());
        response.setComment(rating.getComment());
        response.setCreatedAt(rating.getCreatedAt());
        return response;
    }
}