package com.example.Movie.repository;

import com.example.Movie.model.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    
    List<Rating> findByMovieId(Long movieId);
    Page<Rating> findByMovieId(Long movieId, Pageable pageable);
    List<Rating> findByUserId(Long userId);
    Page<Rating> findByUserId(Long userId, Pageable pageable);
    Optional<Rating> findByMovieIdAndUserId(Long movieId, Long userId);

    
    List<Rating> findByMovieIdAndDeletedFalse(Long movieId);
    Page<Rating> findByMovieIdAndDeletedFalse(Long movieId, Pageable pageable);
    boolean existsByMovieIdAndUserIdAndDeletedFalse(Long movieId, Long userId);

    
    List<Rating> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime date);
    Page<Rating> findByCreatedAtAfter(LocalDateTime date, Pageable pageable);

    
    @Query("SELECT AVG(r.stars) FROM Rating r WHERE r.movie.id = :movieId AND r.deleted = false")
    Double calculateAverageRating(@Param("movieId") Long movieId);

    @Query("SELECT COUNT(r) FROM Rating r WHERE r.movie.id = :movieId AND r.deleted = false")
    Long countByMovieId(@Param("movieId") Long movieId);

    @Query("SELECT r.stars, COUNT(r) FROM Rating r WHERE r.movie.id = :movieId AND r.deleted = false GROUP BY r.stars ORDER BY r.stars")
    List<Object[]> getRatingStatistics(@Param("movieId") Long movieId);

    
    List<Rating> findByMovieIdAndStars(Long movieId, Integer stars);
    List<Rating> findByMovieIdAndStarsGreaterThanEqual(Long movieId, Integer stars);
    List<Rating> findByCommentIsNotNull();
    List<Rating> findByMovieIdAndCommentIsNotNull(Long movieId);

    @Query("SELECT r FROM Rating r WHERE LOWER(r.comment) LIKE LOWER(CONCAT('%', :text, '%')) AND r.deleted = false")
    List<Rating> searchByComment(@Param("text") String text, Pageable pageable);
}