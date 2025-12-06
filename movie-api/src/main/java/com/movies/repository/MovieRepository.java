package com.movies.repository;

import com.movies.model.Movie;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByGenre(String genre);
    List<Movie> findByReleaseYear(Integer releaseYear);

    // Load ratings eagerly to avoid N+1 query problem
    @EntityGraph(attributePaths = "ratings")
    @Override
    List<Movie> findAll();

    // Load ratings eagerly when fetching by ID
    @EntityGraph(attributePaths = "ratings")
    @Override
    Optional<Movie> findById(Long id);
}
