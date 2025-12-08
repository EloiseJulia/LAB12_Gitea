package com.movies.movie_api.repository;

import com.movies.movie_api.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    // Custom query method to find movies by genre
    List<Movie> findByGenre(String genre);

    // Custom query method to find movies by release year
    List<Movie> findByReleaseYear(Integer releaseYear);
}
