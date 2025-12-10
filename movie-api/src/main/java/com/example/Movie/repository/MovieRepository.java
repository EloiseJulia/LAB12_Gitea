package com.example.Movie.repository;

import com.example.Movie.model.Movie;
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
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    // Find movies by genre
    List<Movie> findByGenre(String genre);
    
    // Find movies by release year
    List<Movie> findByReleaseYear(Integer releaseYear);
    
    // Find movies by director (case-insensitive)
    List<Movie> findByDirectorContainingIgnoreCase(String director);
    
    // Find movies by title (case-insensitive)
    List<Movie> findByTitleContainingIgnoreCase(String title);
    
    // Find non-deleted movies
    List<Movie> findByDeletedFalse();
    
    // Find movie by ID and not deleted
    Optional<Movie> findByIdAndDeletedFalse(Long id);
    
    // Search movies by multiple criteria
    @Query("SELECT m FROM Movie m WHERE " +
           "(:title IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:director IS NULL OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%'))) AND " +
           "(:genre IS NULL OR LOWER(m.genre) LIKE LOWER(CONCAT('%', :genre, '%'))) AND " +
           "(:minYear IS NULL OR m.releaseYear >= :minYear) AND " +
           "(:maxYear IS NULL OR m.releaseYear <= :maxYear) AND " +
           "m.deleted = false")
    Page<Movie> searchMovies(
            @Param("title") String title,
            @Param("director") String director,
            @Param("genre") String genre,
            @Param("minYear") Integer minYear,
            @Param("maxYear") Integer maxYear,
            Pageable pageable);
    
    // Find trending movies (movies with most ratings in the last period)
    @Query("SELECT m FROM Movie m " +
           "LEFT JOIN Rating r ON m.id = r.movie.id " +
           "WHERE r.createdAt >= :since AND r.deleted = false AND m.deleted = false " +
           "GROUP BY m.id " +
           "ORDER BY COUNT(r.id) DESC")
    List<Movie> findTrendingMovies(@Param("since") LocalDateTime since, Pageable pageable);
    
    // Find movies with highest average rating
    @Query("SELECT m FROM Movie m " +
           "LEFT JOIN Rating r ON m.id = r.movie.id " +
           "WHERE r.deleted = false AND m.deleted = false " +
           "GROUP BY m.id " +
           "HAVING COUNT(r.id) >= :minRatings " +
           "ORDER BY AVG(r.stars) DESC")
    List<Movie> findTopRatedMovies(@Param("minRatings") int minRatings, Pageable pageable);
    
    // Check if movie exists and is not deleted
    boolean existsByIdAndDeletedFalse(Long id);
    
    // Count movies by genre
    @Query("SELECT m.genre, COUNT(m) FROM Movie m WHERE m.deleted = false GROUP BY m.genre")
    List<Object[]> countMoviesByGenre();
    
    // Find all movies with pagination and not deleted
    Page<Movie> findByDeletedFalse(Pageable pageable);
}