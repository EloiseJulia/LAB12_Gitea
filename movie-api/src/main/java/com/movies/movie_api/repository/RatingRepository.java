package com.movies.movie_api.repository;

import com.movies.movie_api.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    /**
     * 修复错误 2: 添加 findByMovieId 方法
     * Spring Data JPA 会自动生成 SQL: SELECT * FROM ratings WHERE movie_id = ?
     */
    List<Rating> findByMovieId(Long movieId);
}