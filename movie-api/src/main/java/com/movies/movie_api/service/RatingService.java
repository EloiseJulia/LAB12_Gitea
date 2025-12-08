package com.movies.movie_api.service;

import com.movies.movie_api.dto.request.AddRatingRequest;
import com.movies.movie_api.dto.response.RatingResponse;
import com.movies.movie_api.exception.InvalidRatingException;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.springframework.stereotype.Service;

@Service
public class RatingService {

    private final RatingRepository ratingRepo;
    private final MovieRepository movieRepo;

    public RatingService(RatingRepository ratingRepo, MovieRepository movieRepo) {
        this.ratingRepo = ratingRepo;
        this.movieRepo = movieRepo;
    }

    public RatingResponse addRating(AddRatingRequest req) {

        Movie movie = movieRepo.findById(req.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(req.getMovieId()));

        if (req.getStars() < 1 || req.getStars() > 5) {
            throw new InvalidRatingException("Stars must be between 1 and 5.");
        }

        Rating rating = new Rating(
                movie,
                req.getUserName(),
                req.getStars(),
                req.getComment()
        );

        ratingRepo.save(rating);

        return toResponse(rating);
    }

    public RatingResponse toResponse(Rating rating) {
        return new RatingResponse(
                rating.getUserName(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt()
        );
    }
}
