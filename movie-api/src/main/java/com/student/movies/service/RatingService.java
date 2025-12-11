package com.student.movies.service;

import com.student.movies.dto.AddRatingRequest;
import com.student.movies.dto.RatingResponse;
import com.student.movies.exception.ResourceNotFoundException;
import com.student.movies.model.Movie;
import com.student.movies.model.Rating;
import com.student.movies.repository.MovieRepository;
import com.student.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    public RatingResponse addRating(AddRatingRequest req) {
        Long movieId = req.getMovieId();
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie with id " + movieId + " not found"));

        Rating rating = new Rating();
        rating.setMovieId(movie.getId());
        rating.setUserName(req.getUserName());
        rating.setStars(req.getStars());
        rating.setComment(req.getComment());
        rating.setCreatedAt(LocalDateTime.now());

        Rating saved = ratingRepository.save(rating);
        return convertToResponse(saved);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie with id " + movieId + " not found");
        }
        List<Rating> list = ratingRepository.findByMovieId(movieId);
        return list.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    private RatingResponse convertToResponse(Rating r) {
        RatingResponse rr = new RatingResponse();
        rr.setId(r.getId());
        rr.setUserName(r.getUserName());
        rr.setStars(r.getStars());
        rr.setComment(r.getComment());
        rr.setCreatedAt(r.getCreatedAt());
        return rr;
    }
}
