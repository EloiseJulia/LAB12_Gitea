package com.xianqinglin.movies.service;

import com.xianqinglin.movies.dto.AddRatingRequest;
import com.xianqinglin.movies.dto.RatingResponse;
import com.xianqinglin.movies.exception.MovieNotFoundException;
import com.xianqinglin.movies.model.Movie;
import com.xianqinglin.movies.model.Rating;
import com.xianqinglin.movies.repository.MovieRepository;
import com.xianqinglin.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
public class RatingService {

    private final MovieRepository movieRepository;
    private final RatingRepository ratingRepository;

    public RatingService(MovieRepository movieRepository,
            RatingRepository ratingRepository) {
        this.movieRepository = movieRepository;
        this.ratingRepository = ratingRepository;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        Rating rating = buildRating(movie, request);
        Rating saved = ratingRepository.save(rating);
        return convertToResponse(saved);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        return ratingRepository.findByMovieId(movieId)
                .stream()
                .map(this::convertToResponse)
                .collect(toList());
    }

    private Rating buildRating(Movie movie, AddRatingRequest req) {
        Rating r = new Rating();
        r.setMovie(movie);
        r.setUserName(req.getUserName().trim());
        r.setStars(req.getStars());
        r.setComment(req.getComment());
        r.setCreatedAt(LocalDateTime.now());
        return r;
    }

    private RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getUserName(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt());
    }
}