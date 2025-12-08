package com.movies.repository;

import com.movies.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    // Custom query method to find all ratings by movie ID
    List<Rating> findByMovieId(Long movieId);
}