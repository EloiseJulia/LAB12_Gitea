// src/main/java/com/movies/repository/MovieRepository.java
package com.movies.movie_api.repository;

import com.movies.movie_api.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByGenre(String genre);

    List<Movie> findByReleaseYear(Integer year);
}