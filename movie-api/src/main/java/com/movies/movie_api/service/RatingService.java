package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.entity.Rating; // 引入 Rating 实体
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RatingService { // 文件名必须匹配这个公共类名

    private final RatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    
    // 注入 Repository 依赖
    public RatingService(RatingRepository ratingRepository, MovieRepository movieRepository) {
        this.ratingRepository = ratingRepository;
        this.movieRepository = movieRepository;
    }

    /**
     * 为指定的电影创建评分。
     */
    public Rating createRating(Long movieId, int score) {

        // 1. 校验分数范围
        if (score < 1 || score > 10) {
            throw new IllegalArgumentException("评分必须在 1 到 10 之间.");
        }

        // 2. 查找电影
        Optional<Movie> movieOptional = movieRepository.findById(movieId);
        if (movieOptional.isEmpty()) {
            throw new IllegalArgumentException("找不到 ID 为 " + movieId + " 的电影.");
        }
        Movie movie = movieOptional.get();

        // 3. 创建并保存评分
        Rating rating = new Rating();
        rating.setScore(score);
        rating.setMovie(movie);
        // rating.setCreatedAt(LocalDateTime.now()); // 移除此行，因为实体中使用了 @CreationTimestamp 自动设置

        return ratingRepository.save(rating);
    }

    /**
     * 根据电影 ID 获取所有评分。
     */
    public List<Rating> getRatingsByMovieId(Long movieId) {

        // 确保 RatingRepository 中有 findByMovieId 方法 (已在上次修复中确认)
        return ratingRepository.findByMovieId(movieId);
    }
}