package com.movies.movie_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.movies.movie_api.model.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    List<Movie> findByGenre(String genre);
    
    List<Movie> findByReleaseYear(Integer releaseYear);
    
    List<Movie> findByTitleContainingIgnoreCase(String title);
    
    @Query("SELECT m FROM Movie m WHERE m.genre = :genre AND m.releaseYear = :year")
    List<Movie> findByGenreAndYear(@Param("genre") String genre, @Param("year") Integer year);
    
    boolean existsById(Long id);
    
    @Query("SELECT m FROM Movie m LEFT JOIN FETCH m.ratings WHERE m.id = :id")
    Optional<Movie> findByIdWithRatings(@Param("id") Long id);
}