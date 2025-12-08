package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository; // 需要用到它来查电影

    // 1. 添加评分
    public RatingResponse addRating(@NonNull AddRatingRequest request) {
        // 关键逻辑: 必须先找到关联的电影
        Long movieId = Objects.requireNonNull(request.getMovieId(), "movieId cannot be null");
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        // 创建 Entity
        Rating rating = new Rating(
                movie,
                request.getUserName(),
                request.getStars(),
                request.getComment());

        // 保存到数据库
        Rating savedRating = ratingRepository.save(rating);

        // 转成 DTO 返回
        return convertToResponse(savedRating);
    }

    // 2. 获取某电影的所有评分
    public List<RatingResponse> getRatingsByMovieId(@NonNull Long movieId) {
        // 先检查电影是否存在 (这是一个好习惯)
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }

        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // --- 辅助方法 ---

    private RatingResponse convertToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setUserName(rating.getUserName());
        response.setStars(rating.getStars());
        response.setComment(rating.getComment());
        response.setCreatedAt(rating.getCreatedAt());
        return response;
    }
}