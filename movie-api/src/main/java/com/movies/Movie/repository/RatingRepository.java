package com.movies.Movie.repository;

import com.movies.Movie.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByMovieId(Long movieId);

    boolean existsByMovieIdAndUsername(Long movieId, String username);
}