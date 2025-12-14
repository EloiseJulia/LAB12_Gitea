package com.movies.repository;

import com.movies.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    // Custom query method to find all ratings by movie ID
    @Query("SELECT r FROM Rating r WHERE r.movie.id = :movieId")
    List<Rating> findByMovieId(@Param("movieId") Long movieId);
}

