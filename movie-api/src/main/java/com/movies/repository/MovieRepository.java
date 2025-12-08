package com.movies.repository;

import com.movies.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    // Custom query method to find movies by genre
    List<Movie> findByGenre(String genre);

    // Custom query method to find movies by release year
    List<Movie> findByReleaseYear(Integer releaseYear);
}