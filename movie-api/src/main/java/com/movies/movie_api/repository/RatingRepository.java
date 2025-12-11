// src/main/java/com/movies/repository/RatingRepository.java
package com.movies.movie_api.repository;

import com.movies.movie_api.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByMovieId(Long movieId);
}