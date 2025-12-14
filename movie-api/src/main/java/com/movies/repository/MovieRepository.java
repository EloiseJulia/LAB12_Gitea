package com.movies.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.movies.model.Movie;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByGenre(String genre);
    List<Movie> findByReleaseYear(Integer releaseYear);
}
