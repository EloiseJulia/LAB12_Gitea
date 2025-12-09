package com.movies.service;

import com.movies.dto.RatingDTO;
import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.exception.MovieNotFoundException;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RatingService {
    
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    
    @Transactional(readOnly = true)
    public List<RatingDTO> getRatingsByMovieId(Long movieId) {
        validateMovieExists(movieId);
        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public RatingDTO addRatingToMovie(Long movieId, RatingDTO ratingDTO) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + movieId));
        
        validateRatingScore(ratingDTO.getScore());
        
        Rating rating = Rating.builder()
                .score(ratingDTO.getScore())
                .comment(ratingDTO.getComment())
                .reviewerName(ratingDTO.getReviewerName())
                .movie(movie)
                .build();
        
        Rating savedRating = ratingRepository.save(rating);
        log.info("Added rating for movie {} by reviewer {}", movie.getTitle(), ratingDTO.getReviewerName());
        return convertToDTO(savedRating);
    }
    
    public void deleteRating(Long id) {
        if (!ratingRepository.existsById(id)) {
            throw new IllegalArgumentException("Rating not found with id: " + id);
        }
        ratingRepository.deleteById(id);
        log.info("Deleted rating with id: {}", id);
    }
    
    @Transactional(readOnly = true)
    public Double getAverageRatingForMovie(Long movieId) {
        validateMovieExists(movieId);
        return ratingRepository.findAverageRatingByMovieId(movieId)
                .orElse(0.0);
    }
    
    private void validateMovieExists(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException("Movie not found with id: " + movieId);
        }
    }
    
    private void validateRatingScore(Integer score) {
        if (score < 1 || score > 10) {
            throw new IllegalArgumentException("Rating score must be between 1 and 10");
        }
    }
    
    private RatingDTO convertToDTO(Rating rating) {
        return RatingDTO.builder()
                .id(rating.getId())
                .score(rating.getScore())
                .comment(rating.getComment())
                .reviewerName(rating.getReviewerName())
                .movieId(rating.getMovie().getId())
                .build();
    }
}