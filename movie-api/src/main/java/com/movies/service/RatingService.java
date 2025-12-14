package com.movies.service;

import com.movies.dto.RatingDTO;
import com.movies.dto.RatingSimpleDTO;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    public List<RatingSimpleDTO> getAllRatingDTOs() {
        List<Rating> ratings = ratingRepository.findAll();
        List<RatingSimpleDTO> dtos = new ArrayList<>();
        for (Rating r : ratings) {
            dtos.add(new RatingSimpleDTO(r.getId(), r.getScore(), r.getUsername()));
        }
        return dtos;
    }

    public RatingSimpleDTO getRatingDTOById(Long id) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rating not found"));
        return new RatingSimpleDTO(rating.getId(), rating.getScore(), rating.getUsername());
    }

    public Double getAverageRating(Long movieId) {
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        if (ratings.isEmpty()) {
            return 0.0;
        }
        int sum = 0;
        for (Rating r : ratings) {
            sum += r.getScore();
        }
        return (double) sum / ratings.size();
    }

    public void createRating(RatingDTO ratingDTO) {
        Movie movie = movieRepository.findById(ratingDTO.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + ratingDTO.getMovieId()));
        
        Rating rating = new Rating();
        rating.setScore(ratingDTO.getScore());
        rating.setComment(ratingDTO.getComment());
        rating.setUsername(ratingDTO.getUsername());
        rating.setMovie(movie);
        
        ratingRepository.save(rating);
    }

    public RatingSimpleDTO updateRating(Long id, RatingDTO ratingDTO) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rating not found"));
        
        if (ratingDTO.getMovieId() != null) {
            Movie movie = movieRepository.findById(ratingDTO.getMovieId())
                    .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + ratingDTO.getMovieId()));
            rating.setMovie(movie);
        }
        
        rating.setScore(ratingDTO.getScore());
        rating.setComment(ratingDTO.getComment());
        rating.setUsername(ratingDTO.getUsername());
        
        Rating updated = ratingRepository.save(rating);
        return new RatingSimpleDTO(updated.getId(), updated.getScore(), updated.getUsername());
    }

    public void deleteRating(Long id) {
        if (!ratingRepository.existsById(id)) {
            throw new RuntimeException("Rating not found");
        }
        ratingRepository.deleteById(id);
    }

  
    public List<RatingSimpleDTO> getRatingsByMovieId(Long movieId) {
        List<Rating> ratings = ratingRepository.findByMovieId(movieId);
        List<RatingSimpleDTO> dtos = new ArrayList<>();
        for (Rating r : ratings) {
            dtos.add(new RatingSimpleDTO(r.getId(), r.getScore(), r.getUsername()));
        }
        return dtos;
    }
}