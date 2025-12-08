// MovieRepository.java
package com.movies.demo.repository;

import com.movies.demo.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByGenre(String genre);

    List<Movie> findByReleaseYear(Integer year);
}