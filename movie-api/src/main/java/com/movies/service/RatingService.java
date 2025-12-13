package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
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

    public RatingResponse addRating(AddRatingRequest request) {
        // 验证movieId是否有效
        Long movieId = request.getMovieId();
        if (movieId == null || movieId <= 0) {
            throw new IllegalArgumentException("Movie ID must be a positive number");
        }
        
        // 验证电影是否存在
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));
        
        // 验证星星评分
        Integer stars = request.getStars();
        if (stars == null || stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Stars must be between 1 and 5");
        }
        
        // 验证用户名
        String userName = request.getUserName();
        if (userName == null || userName.trim().isEmpty()) {
            throw new IllegalArgumentException("User name is required");
        }
        if (userName.length() < 2 || userName.length() > 50) {
            throw new IllegalArgumentException("User name must be 2-50 characters");
        }
        
        // 验证评论长度
        String comment = request.getComment();
        if (comment != null && comment.length() > 500) {
            throw new IllegalArgumentException("Comment cannot exceed 500 characters");
        }
        
        // 创建评分实体
        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setUserName(userName.trim());
        rating.setStars(stars);
        rating.setComment(comment != null ? comment.trim() : null);
        rating.setCreatedAt(LocalDateTime.now());
        
        // 保存评分
        Rating savedRating = ratingRepository.save(rating);
        
        // 转换为响应DTO
        return convertToResponse(savedRating);
    }

    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        // 验证ID是否有效
        if (movieId == null || movieId <= 0) {
            throw new IllegalArgumentException("Movie ID must be a positive number");
        }
        
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }
        
        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // 转换实体到DTO
    private RatingResponse convertToResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getUserName(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt()
        );
    }
}