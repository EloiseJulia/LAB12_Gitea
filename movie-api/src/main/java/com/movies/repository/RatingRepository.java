package com.movies.repository;

import com.movies.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    List<Rating> findByMovieId(Long movieId);
    
    List<Rating> findByReviewerName(String reviewerName);
    
    Optional<Rating> findById(Long id);
    
    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.movie.id = :movieId")
    Double findAverageRatingByMovieId(@Param("movieId") Long movieId);
    
    @Query("SELECT COUNT(r) FROM Rating r WHERE r.movie.id = :movieId")
    Long countRatingsByMovieId(@Param("movieId") Long movieId);
    
    @Query("SELECT r FROM Rating r WHERE r.score >= :minScore")
    List<Rating> findByMinScore(@Param("minScore") Integer minScore);
}
