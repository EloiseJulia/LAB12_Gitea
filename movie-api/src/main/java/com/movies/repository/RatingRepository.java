package com.movies.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.movies.model.Rating;
import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByMovieId(Long movieId);
}
