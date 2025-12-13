// 文件路径: movie-api/src/main/java/com/movies/repository/RatingRepository.java
package com.movies.repository;

import com.movies.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    
    List<Rating> findByMovieId(Long movieId);
}