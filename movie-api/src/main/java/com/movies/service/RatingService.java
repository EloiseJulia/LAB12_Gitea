package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {
    private final RatingRepository ratingRepository;
    private final MovieService movieService;

    public RatingService(RatingRepository ratingRepository, MovieService movieService) {
        this.ratingRepository = ratingRepository;
        this.movieService = movieService;
    }

    public RatingResponse addRating(AddRatingRequest request) {
        if (request.getStars() < 1 || request.getStars() > 5) {
            throw new IllegalArgumentException("Stars must be 1-5");
        }
        // 确保电影存在
        Movie movie = movieService.getMovieEntityById(request.getMovieId());
        
        Rating rating = new Rating(movie, request.getUserName(), request.getStars(), request.getComment());
        Rating saved = ratingRepository.save(rating);
        
        return new RatingResponse(saved.getId(), saved.getUserName(), saved.getStars(), saved.getComment(), saved.getCreatedAt());
    }

    public List<RatingResponse> getRatingsForMovie(Long movieId) {
        // 检查电影是否存在
        movieService.getMovieEntityById(movieId);
        
        return ratingRepository.findByMovieId(movieId).stream()
                .map(r -> new RatingResponse(r.getId(), r.getUserName(), r.getStars(), r.getComment(), r.getCreatedAt()))
                .collect(Collectors.toList());
    }
}