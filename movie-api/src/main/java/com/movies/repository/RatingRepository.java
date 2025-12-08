package com.movies.repository;

import com.movies.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    List<Rating> findByMovieId(Long movieId);
    
    List<Rating> findByUserId(Long userId);
    
    Optional<Rating> findByMovieIdAndUserId(Long movieId, Long userId);
    
    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.movie.id = :movieId")
    Double getAverageRatingByMovieId(Long movieId);
    
    @Query("SELECT COUNT(r) FROM Rating r WHERE r.movie.id = :movieId")
    Long countByMovieId(Long movieId);
    
    boolean existsByMovieIdAndUserId(Long movieId, Long userId);
}

