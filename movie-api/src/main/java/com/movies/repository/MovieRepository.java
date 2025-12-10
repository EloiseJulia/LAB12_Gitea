package com.movies.repository;

import com.movies.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    List<Movie> findByTitleContainingIgnoreCase(String title);
    
    List<Movie> findByDirectorContainingIgnoreCase(String director);
    
    List<Movie> findByReleaseYear(Integer releaseYear);
    
    Optional<Movie> findById(Long id);
    
    @Query("SELECT m FROM Movie m WHERE m.title LIKE %:keyword% OR m.director LIKE %:keyword%")
    List<Movie> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT m FROM Movie m WHERE m.releaseYear BETWEEN :startYear AND :endYear")
    List<Movie> findByReleaseYearBetween(@Param("startYear") Integer startYear, 
                                        @Param("endYear") Integer endYear);
}
