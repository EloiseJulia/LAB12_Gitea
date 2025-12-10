package com.movies.repository;

import com.movies.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByTitleContainingIgnoreCase(String title);
    List<Movie> findByDirector(String director);
    List<Movie> findByGenre(String genre);
    List<Movie> findByReleaseYear(Integer year);
}