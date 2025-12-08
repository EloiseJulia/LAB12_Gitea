package com.movies.repository;

import com.movies.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    List<Rating> findByMovieId(Long movieId);
    
    @Query("SELECT AVG(r.stars) FROM Rating r WHERE r.movie.id = :movieId")
    Double findAverageRatingByMovieId(Long movieId);
    
    boolean existsByMovieIdAndUserName(Long movieId, String userName);
}