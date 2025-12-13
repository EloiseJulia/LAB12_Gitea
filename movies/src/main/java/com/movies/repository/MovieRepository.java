package com.movies.repository;

import com.movies.model.Movie;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByGenre(String genre);

    List<Movie> findByReleaseYear(Integer releaseYear);

    boolean existsByTitleAndDirectorAndReleaseYear(String title, String director, Integer releaseYear);
}