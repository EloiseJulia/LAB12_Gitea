package com.movies.movie_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.movies.movie_api.model.Rating;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    @Query("SELECT r FROM Rating r WHERE r.movie.id = :movieId ORDER BY r.createdAt DESC")
    List<Rating> findByMovieId(@Param("movieId") Long movieId);
    
    @Query("SELECT COALESCE(AVG(r.stars), 0) FROM Rating r WHERE r.movie.id = :movieId")
    Double findAverageRatingByMovieId(@Param("movieId") Long movieId);
    
    @Query("SELECT COUNT(r) FROM Rating r WHERE r.movie.id = :movieId")
    Integer countRatingsByMovieId(@Param("movieId") Long movieId);
    
    List<Rating> findByUserName(String userName);
}