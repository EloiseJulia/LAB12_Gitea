package com.movies.service;
import com.movies.dto.AddRatingRequest;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
@Service
public class RatingService {
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository; this.movieRepository = movieRepository;
    }
    public void addRating(AddRatingRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        Rating rating = new Rating();
        rating.setMovie(movie); rating.setUserName(request.getUserName());
        rating.setStars(request.getStars()); rating.setComment(request.getComment());
        rating.setCreatedAt(LocalDateTime.now());
        ratingRepository.save(rating);
    }
}
