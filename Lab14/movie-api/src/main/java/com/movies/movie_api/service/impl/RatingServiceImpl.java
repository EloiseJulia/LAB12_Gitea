package com.movies.movie_api.service.impl;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.entity.Rating;
import com.movies.movie_api.repository.RatingRepository;
import com.movies.movie_api.service.MovieService;
import com.movies.movie_api.service.RatingService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final MovieService movieService;

    // 构造函数注入
    public RatingServiceImpl(RatingRepository ratingRepository, MovieService movieService) {
        this.ratingRepository = ratingRepository;
        this.movieService = movieService;
    }

    @Override
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }

    @Override
    public Rating getRatingById(Long id) {
        return ratingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Rating not found with id: " + id));
    }

    @Override
    @Transactional
    public Rating createRating(Rating rating) {
        Movie movie = movieService.getMovieById(rating.getMovie().getId());
        rating.setMovie(movie);
        return ratingRepository.save(rating);
    }

    @Override
    @Transactional
    public Rating updateRating(Long id, Rating rating) {
        Rating existingRating = getRatingById(id);

        existingRating.setValue(rating.getValue());
        existingRating.setComment(rating.getComment());

        if (rating.getMovie() != null && !rating.getMovie().getId().equals(existingRating.getMovie().getId())) {
            Movie newMovie = movieService.getMovieById(rating.getMovie().getId());
            existingRating.setMovie(newMovie);
        }

        return ratingRepository.save(existingRating);
    }

    @Override
    @Transactional
    public void deleteRating(Long id) {
        if (!existsById(id)) {
            throw new EntityNotFoundException("Rating not found with id: " + id);
        }
        ratingRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return ratingRepository.existsById(id);
    }
}