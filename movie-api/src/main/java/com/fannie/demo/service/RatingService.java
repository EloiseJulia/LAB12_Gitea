package com.fannie.demo.service;

import com.fannie.demo.model.Movie;
import com.fannie.demo.model.Rating;
import com.fannie.demo.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RatingService {
    private final RatingRepository ratingRepository;
    private final MovieService movieService; 

    public RatingService(RatingRepository ratingRepository, MovieService movieService) {
        this.ratingRepository = ratingRepository;
        this.movieService = movieService;
    }

    @Transactional
    public Rating addRating(Long movieId, Integer score) {
        // 1. 验证评分有效性 (考试要求之一：测试边缘和错误情况)
        if (score == null || score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5."); 
        }

        // 2. 验证电影存在性 (使用 MovieService，若不存在则抛出 404)
        Movie movie = movieService.findById(movieId);
        
        // 3. 创建并保存评分
        Rating rating = new Rating();
        rating.setScore(score);
        rating.setMovie(movie);
        
        return ratingRepository.save(rating);
    }
}