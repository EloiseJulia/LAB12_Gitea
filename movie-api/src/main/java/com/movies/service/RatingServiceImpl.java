// 文件路径: movie-api/src/main/java/com/movies/service/RatingServiceImpl.java
package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;

    public RatingServiceImpl(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional // 涉及到数据库写操作，需要事务
    public RatingResponse addRating(AddRatingRequest request) {
        // 1. 检查电影是否存在
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(request.getMovieId()));

        // 2. 将 DTO 转换为 Entity
        Rating newRating = new Rating(
                request.getUserName(),
                request.getStars(),
                request.getComment(),
                movie // 关联到查询到的 Movie 实体
        );

        // 3. 保存评分
        newRating = ratingRepository.save(newRating);
        
        // 4. 将 Entity 转换为 Response DTO 并返回
        return convertToResponseDto(newRating);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        // 检查电影是否存在，确保返回 404 而不是空列表 (如果 Movie 不存在的话)
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException(movieId);
        }

        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * 私有方法：将 Rating 实体转换为 RatingResponse DTO
     */
    private RatingResponse convertToResponseDto(Rating rating) {
        RatingResponse dto = new RatingResponse();
        dto.setId(rating.getId());
        dto.setUserName(rating.getUserName());
        dto.setStars(rating.getStars());
        dto.setComment(rating.getComment());
        dto.setCreatedAt(rating.getCreatedAt());
        return dto;
    }
}