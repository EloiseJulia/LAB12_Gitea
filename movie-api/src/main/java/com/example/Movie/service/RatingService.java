package com.example.Movie.service;

import com.example.Movie.dto.AddRatingRequest;
import com.example.Movie.dto.RatingResponse;
import com.example.Movie.exception.MovieNotFoundException;
import com.example.Movie.exception.InvalidRatingException;
import com.example.Movie.model.Movie;
import com.example.Movie.model.Rating;
import com.example.Movie.model.User;
import com.example.Movie.repository.MovieRepository;
import com.example.Movie.repository.RatingRepository;
import com.example.Movie.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Profile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional

public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    public RatingService(RatingRepository ratingRepository, 
                        MovieRepository movieRepository, 
                        UserRepository userRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
    }

    @Caching(evict = {
        @CacheEvict(value = "averageRating", key = "#request.movieId"),
        @CacheEvict(value = "movie", key = "#request.movieId")
    })
    public RatingResponse addRating(AddRatingRequest request) {
        // Validate movie exists
        Movie movie = movieRepository.findByIdAndDeletedFalse(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        // Validate user exists
        User user = userRepository.findByIdAndDeletedFalse(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if user has already rated this movie
        if (ratingRepository.existsByMovieIdAndUserIdAndDeletedFalse(
                request.getMovieId(), request.getUserId())) {
            throw new InvalidRatingException("User has already rated this movie");
        }

        // Create and save rating
        Rating rating = new Rating(movie, user, request.getStars(), request.getComment());
        Rating savedRating = ratingRepository.save(rating);

        return convertToResponse(savedRating);
    }

    @Cacheable(value = "ratingsByMovie", key = "#movieId + '-' + #pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<RatingResponse> getRatingsByMovieId(Long movieId, Pageable pageable) {
        // Validate movie exists
        if (!movieRepository.existsByIdAndDeletedFalse(movieId)) {
            throw new MovieNotFoundException(movieId);
        }

        return ratingRepository.findByMovieIdAndDeletedFalse(movieId, pageable)
                .map(this::convertToResponse);
    }

    public List<RatingResponse> getMyRatings() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ratingRepository.findByUserId(user.getId())
                .stream()
                .filter(rating -> !rating.getDeleted())
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Caching(evict = {
        @CacheEvict(value = "averageRating", key = "#movieId"),
        @CacheEvict(value = "ratingsByMovie", key = "#movieId + '*")
    })
    public RatingResponse updateRating(Long ratingId, AddRatingRequest request) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RuntimeException("Rating not found"));

        // Check if current user is the rating owner
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        if (!rating.getUser().getUsername().equals(username)) {
            throw new RuntimeException("You can only update your own ratings");
        }

        // Update rating
        rating.setStars(request.getStars());
        rating.setComment(request.getComment());
        rating.setUpdatedAt(LocalDateTime.now());

        Rating updatedRating = ratingRepository.save(rating);
        return convertToResponse(updatedRating);
    }

    @Caching(evict = {
        @CacheEvict(value = "averageRating", key = "#rating.movie.id"),
        @CacheEvict(value = "ratingsByMovie", key = "#rating.movie.id + '*")
    })
    public void deleteRating(Long ratingId) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RuntimeException("Rating not found"));

        // Check if current user is the rating owner or admin
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        
        if (!rating.getUser().getUsername().equals(username) && !isAdmin) {
            throw new RuntimeException("You can only delete your own ratings");
        }

        // Soft delete
        rating.setDeleted(true);
        rating.setDeletedAt(LocalDateTime.now());
        ratingRepository.save(rating);
    }

    @Cacheable(value = "recentRatings", key = "#limit")
    public List<RatingResponse> getRecentRatings(int limit) {
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        Pageable pageable = Pageable.ofSize(limit);
        
        return ratingRepository.findByCreatedAtAfter(oneWeekAgo, pageable)
                .stream()
                .filter(rating -> !rating.getDeleted())
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<Object[]> getRatingStatistics(Long movieId) {
        return ratingRepository.getRatingStatistics(movieId);
    }

    private RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getMovie().getId(),
                rating.getMovie().getTitle(),
                rating.getUser().getId(),
                rating.getUser().getUsername(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt(),
                rating.getUpdatedAt()
        );
    }
}