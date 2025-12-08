package com.movies.service;

import com.movies.dto.RatingDTO;
import com.movies.exception.DuplicateResourceException;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.ResourceNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.model.User;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import com.movies.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RatingService {
    
    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    
    public List<RatingDTO> getRatingsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie", movieId);
        }
        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public RatingDTO getRatingById(Long id) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rating", id));
        return convertToDTO(rating);
    }
    
    public RatingDTO createRating(RatingDTO ratingDTO, String username) {
        // Validate score
        if (ratingDTO.getScore() < 1 || ratingDTO.getScore() > 10) {
            throw new InvalidRatingException("Score must be between 1 and 10");
        }
        
        Movie movie = movieRepository.findById(ratingDTO.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie", ratingDTO.getMovieId()));
        
        User user = null;
        if (username != null) {
            user = userRepository.findByUsername(username).orElse(null);
            
            // Check if user already rated this movie
            if (user != null && ratingRepository.existsByMovieIdAndUserId(movie.getId(), user.getId())) {
                throw new DuplicateResourceException("You have already rated this movie");
            }
        }
        
        Rating rating = Rating.builder()
                .score(ratingDTO.getScore())
                .comment(ratingDTO.getComment())
                .movie(movie)
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();
        
        Rating savedRating = ratingRepository.save(rating);
        return convertToDTO(savedRating);
    }
    
    public RatingDTO updateRating(Long id, RatingDTO ratingDTO, String username) {
        Rating existingRating = ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rating", id));
        
        // Validate score
        if (ratingDTO.getScore() < 1 || ratingDTO.getScore() > 10) {
            throw new InvalidRatingException("Score must be between 1 and 10");
        }
        
        // Check ownership if user is logged in
        if (username != null && existingRating.getUser() != null) {
            if (!existingRating.getUser().getUsername().equals(username)) {
                throw new InvalidRatingException("You can only update your own ratings");
            }
        }
        
        existingRating.setScore(ratingDTO.getScore());
        existingRating.setComment(ratingDTO.getComment());
        
        Rating updatedRating = ratingRepository.save(existingRating);
        return convertToDTO(updatedRating);
    }
    
    public void deleteRating(Long id, String username) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rating", id));
        
        // Check ownership if user is logged in
        if (username != null && rating.getUser() != null) {
            if (!rating.getUser().getUsername().equals(username)) {
                throw new InvalidRatingException("You can only delete your own ratings");
            }
        }
        
        ratingRepository.delete(rating);
    }
    
    public Double getAverageRating(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie", movieId);
        }
        Double average = ratingRepository.getAverageRatingByMovieId(movieId);
        return average != null ? average : 0.0;
    }
    
    public List<RatingDTO> getUserRatings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return ratingRepository.findByUserId(user.getId()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private RatingDTO convertToDTO(Rating rating) {
        return RatingDTO.builder()
                .id(rating.getId())
                .movieId(rating.getMovie().getId())
                .score(rating.getScore())
                .comment(rating.getComment())
                .username(rating.getUser() != null ? rating.getUser().getUsername() : "Anonymous")
                .createdAt(rating.getCreatedAt())
                .build();
    }
}

