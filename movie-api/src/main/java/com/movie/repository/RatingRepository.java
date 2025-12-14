package com.movie.repository;

import com.movie.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    List<Rating> findByMovieId(Long movieId);
    
    List<Rating> findByMovieIdOrderByCreatedAtDesc(Long movieId);
}