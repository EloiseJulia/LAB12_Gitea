package com.movies.repository;

import com.movies.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    // Custom query method to find movies by genre
    List<Movie> findByGenre(String genre);
    
    // Custom query method to find movies by release year
    List<Movie> findByReleaseYear(Integer releaseYear);
    
    // Custom query method to find movies by director
    List<Movie> findByDirectorContainingIgnoreCase(String director);
}